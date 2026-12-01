package com.mycompany.snakesandladdersproject;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

public class SnakeLadder extends Application {

    private static String SERVER_IP = "3.10.223.64";
    private static int SERVER_PORT = 12345;

    public static final int TILE_SIZE = 40;
    public static final int BOARD_W = 10;
    public static final int BOARD_H = 10;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private final Dice dice = new Dice();
    private Player me, opponent;
    private int myId = 0;
    private boolean myTurn = false;
    private boolean gameOver = false;

    private Button startBtn, myBtn, surrenderBtn, exitBtn;
    private Label statusLbl;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Snakes & Ladders");
        stage.setScene(new Scene(createContent()));
        stage.show();
    }

    private Pane createContent() {
        Pane root = new Pane();
        root.setPrefSize(BOARD_W * TILE_SIZE, BOARD_H * TILE_SIZE + 120);

        ImageView board = new ImageView(new Image(getClass().getResourceAsStream("/image/image.jpg")));
        board.setFitWidth(BOARD_W * TILE_SIZE);
        board.setFitHeight(BOARD_H * TILE_SIZE);
        root.getChildren().add(board);

        myBtn = new Button("Roll");
        surrenderBtn = new Button("Surrender");
        exitBtn = new Button("Exit");
        startBtn = new Button("Start");

        myBtn.setTranslateX(30);
        myBtn.setTranslateY(BOARD_H * TILE_SIZE + 50);
        surrenderBtn.setTranslateX(110);
        surrenderBtn.setTranslateY(BOARD_H * TILE_SIZE + 50);
        exitBtn.setTranslateX(220);
        exitBtn.setTranslateY(BOARD_H * TILE_SIZE + 50);
        startBtn.setTranslateX(320);
        startBtn.setTranslateY(BOARD_H * TILE_SIZE + 50);

        myBtn.setDisable(true);
        surrenderBtn.setDisable(true);
        exitBtn.setDisable(false);

        myBtn.setOnAction(e -> handleRoll());
        surrenderBtn.setOnAction(e -> {
            out.println("SURRENDER:" + myId);
            gameOver = true;
        });
        exitBtn.setOnAction(e -> {
            try {
                if (out != null) {
                    out.println("QUIT:" + myId);
                }
                if (socket != null) {
                    socket.close();
                }
            } catch (Exception ignored) {
            }
            Platform.exit();
            System.exit(0);
        });
        startBtn.setOnAction(e -> {
            startBtn.setDisable(true);
            connectToServer();
        });

        statusLbl = new Label("Press Start to connect");
        statusLbl.setTranslateX(120);
        statusLbl.setTranslateY(BOARD_H * TILE_SIZE + 20);

        root.getChildren().addAll(myBtn, surrenderBtn, exitBtn, startBtn, statusLbl);
        return root;
    }

    private void connectToServer() {
        new Thread(() -> {
            try {
                Socket s = new Socket();
                s.connect(new InetSocketAddress(SERVER_IP, SERVER_PORT), 5000);
                socket = s;
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                String msg;
                while ((msg = in.readLine()) != null) {
                    final String m = msg;
                    Platform.runLater(() -> handleServerMessage(m));
                }
            } catch (Exception e) {
                Platform.runLater(() -> {
                    statusLbl.setText("Connection failed: " + e.getMessage());
                    startBtn.setDisable(false);
                });
            }
        }, "server-listener").start();
    }

    private void handleServerMessage(String msg) {
        if (gameOver && !(msg.startsWith("WIN") || msg.startsWith("SURRENDER") || msg.startsWith("MOVE"))) {
            return;
        }

        if (msg.startsWith("WAITING")) {
            statusLbl.setText("Waiting for second player...");
        } else if (msg.startsWith("START:")) {
            myId = Integer.parseInt(msg.split(":")[1]);
            initPlayers();
            statusLbl.setText("Game starts – " + (myId == 1 ? "You" : "Opponent") + " roll first");
        } else if (msg.startsWith("TURN:")) {
            if (gameOver) {
                return;
            }
            int pid = Integer.parseInt(msg.split(":")[1]);
            myTurn = (pid == myId);
            myBtn.setDisable(!myTurn);
            statusLbl.setText(myTurn ? "Your turn – roll" : "Opponent's turn");
            surrenderBtn.setDisable(false);
        } else if (msg.startsWith("MOVE:")) {
            String[] p = msg.split(":");
            int pid = Integer.parseInt(p[1]), roll = Integer.parseInt(p[2]);
            applyMove(pid, roll);
            Player player = (pid == myId) ? me : opponent;
            if (player.getCurrPosition() == 100 && !gameOver) {
                out.println("WIN:" + pid);
            }
        } else if (msg.startsWith("WIN:")) {
            if (gameOver) {
                return;
            }
            gameOver = true;

            int pid = Integer.parseInt(msg.split(":")[1]);
            String winnerColor = (pid == 1) ? "Black" : "White";

            myBtn.setDisable(true);
            surrenderBtn.setDisable(true);
            exitBtn.setDisable(true);

            Platform.runLater(() -> {
                Stage endStage = EndPanel.getStage(winnerColor);
                endStage.setOnShown(e -> {
                    ((Stage) myBtn.getScene().getWindow()).close();
                });
                endStage.show();
            });

        } else if (msg.startsWith("SURRENDER:")) {
            if (gameOver) {
                return;
            }
            gameOver = true;

            int surrendering = Integer.parseInt(msg.split(":")[1]);
            String winnerColor = (surrendering == 1) ? "White" : "Black";

            myBtn.setDisable(true);
            surrenderBtn.setDisable(true);
            exitBtn.setDisable(true);

            EndPanel.show(winnerColor);
            ((Stage) myBtn.getScene().getWindow()).close();
        } else if (msg.startsWith("PLAYER_LEFT:")) {
            if (gameOver) {
                return;
            }
            gameOver = true;

            int quitter = Integer.parseInt(msg.split(":")[1]);
            String winner = (quitter == 1) ? "White" : "Black";

            myBtn.setDisable(true);
            surrenderBtn.setDisable(true);
            exitBtn.setDisable(true);

            EndPanel.show(winner);
            ((Stage) myBtn.getScene().getWindow()).close();
        }
    }

    private void handleRoll() {
        if (!myTurn || myBtn.isDisabled() || gameOver) {
            return;
        }

        int roll = dice.getRolledDiceVal();

        Player current = me;
        if (current.getCurrPosition() + roll > 100) {
            statusLbl.setText("You need an exact roll to win.");
            return;
        }

        out.println("MOVE:" + myId + ":" + roll);
        int nextPlayerId = (myId == 1 ? 2 : 1);
        out.println("TURN:" + nextPlayerId);

        myTurn = false;
        myBtn.setDisable(true);
        statusLbl.setText("Waiting for opponent...");
    }

    private void applyMove(int playerId, int roll) {
        Player player = (playerId == myId ? me : opponent);
        player.movePlayer(roll);

        if (player.getCurrPosition() == 100 && !gameOver) {
            gameOver = true;
            out.println("WIN:" + playerId);
        }
    }

    private void initPlayers() {
        if (me != null) {
            Pane p = (Pane) myBtn.getParent();
            p.getChildren().removeAll(me.getCoin(), opponent.getCoin());
        }
        me = new Player(TILE_SIZE, myId == 1 ? Color.BLACK : Color.WHITE, "Me");
        opponent = new Player(TILE_SIZE - 8, myId == 1 ? Color.WHITE : Color.BLACK, "Opp");
        ((Pane) myBtn.getParent()).getChildren().addAll(me.getCoin(), opponent.getCoin());
    }
}
