/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.snakesandladdersproject;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
/**
 *
 * @author B. Nafi Girgin
 */
public class StartPanel extends Application {

    @Override
    public void start(Stage stage) {
        Label title = new Label("🎲 Welcome to Snakes and Ladders!");
        Button startBtn = new Button("Start Game");

        startBtn.setOnAction(e -> {
            SnakeLadder game = new SnakeLadder();
            try {
                game.start(new Stage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            stage.close();
        });

        VBox layout = new VBox(20, title, startBtn);
        layout.setStyle("-fx-alignment: center; -fx-padding: 100; -fx-font-size: 18;");
        Scene scene = new Scene(layout, 400, 300);
        stage.setTitle("Start Game");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
