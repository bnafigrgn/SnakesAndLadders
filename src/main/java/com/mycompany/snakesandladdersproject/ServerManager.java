package com.mycompany.snakesandladdersproject;

import java.io.*;
import java.net.*;
import java.util.*;

public class ServerManager {

    private static final int PORT = 12345;

    private static final List<ClientHandler> waitingPlayers = new ArrayList<>();
    private static final List<GameSession> gameSessions = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("[SERVER] Starting on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("[SERVER] New player connected: " + socket.getInetAddress());

                ClientHandler handler = new ClientHandler(socket);
                handler.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Each thread handles one client
    static class ClientHandler extends Thread {

        private final Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        private GameSession session;
        private int playerId; // 1 or 2

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void send(String msg) {
            out.println(msg);
        }

        public int getPlayerId() {
            return playerId;
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                synchronized (waitingPlayers) {
                    waitingPlayers.add(this);
                    if (waitingPlayers.size() >= 2) {
                        ClientHandler p1 = waitingPlayers.remove(0);
                        ClientHandler p2 = waitingPlayers.remove(0);

                        GameSession session = new GameSession(p1, p2);
                        gameSessions.add(session);
                        p1.session = session;
                        p2.session = session;

                        p1.playerId = 1;
                        p2.playerId = 2;

                        p1.send("START:1");
                        p2.send("START:2");

                        session.broadcast("TURN:1");
                    } else {
                        send("WAITING");
                    }
                }

                String msg;
                while ((msg = in.readLine()) != null) {
                    System.out.println("[SERVER] Received: " + msg);
                    if (msg.startsWith("MOVE:") || msg.startsWith("TURN:")) {
                        if (session != null) {
                            session.broadcast(msg);
                        }
                    } else if (msg.startsWith("SURRENDER:")) {
                        if (session != null) {
                            session.broadcast(msg); // tell both
                        }
                    } else if (msg.startsWith("QUIT:")) {
                        if (session != null) {
                            session.broadcast("PLAYER_LEFT:" + playerId);
                            session.end();
                            gameSessions.remove(session);
                        }
                        break;
                    }
                }
            } catch (IOException e) {
                System.out.println("[SERVER] Player disconnected unexpectedly.");
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    //
                }
            }
        }
    }

    // Represents a 2-player game session
    static class GameSession {

        private final ClientHandler p1;
        private final ClientHandler p2;
        private boolean gameEnded = false;

        public GameSession(ClientHandler p1, ClientHandler p2) {
            this.p1 = p1;
            this.p2 = p2;
        }

        public void broadcast(String msg) {
            if (gameEnded && (msg.startsWith("TURN") || msg.startsWith("MOVE"))) {
                return;
            }
            if (msg.startsWith("WIN")) {
                gameEnded = true;
            }

            p1.send(msg);
            p2.send(msg);
        }

        public void end() {
            try {
                p1.socket.close();
            } catch (IOException ignored) {
            }
            try {
                p2.socket.close();
            } catch (IOException ignored) {
            }
        }
    }
}
