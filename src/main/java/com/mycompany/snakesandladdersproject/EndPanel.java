/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.snakesandladdersproject;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.application.Platform;
/**
 *
 * @author B. Nafi Girgin
 */
public class EndPanel {
    public static Stage getStage(String winnerColor) {
        Stage stage = new Stage();
        Label resultLabel = new Label(winnerColor + " wins!");
        Button restartBtn = new Button("Back to Start");

        restartBtn.setOnAction(e -> {
            StartPanel sp = new StartPanel();
            try {
                sp.start(new Stage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            stage.close();
        });

        VBox layout = new VBox(20, resultLabel, restartBtn);
        layout.setStyle("-fx-alignment: center; -fx-padding: 100; -fx-font-size: 18;");
        Scene scene = new Scene(layout, 400, 300);
        stage.setTitle("Game Over");
        stage.setScene(scene);
        return stage;
    }

    public static void show(String winnerColor) {
        Platform.runLater(() -> {
            Stage stage = new Stage();
            Label resultLabel = new Label(winnerColor + " wins!");
            Button restartBtn = new Button("Back to Start");

            restartBtn.setOnAction(e -> {
                StartPanel sp = new StartPanel();
                try {
                    sp.start(new Stage());
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                stage.close();
            });

            VBox layout = new VBox(20, resultLabel, restartBtn);
            layout.setStyle("-fx-alignment: center; -fx-padding: 100; -fx-font-size: 18;");
            Scene scene = new Scene(layout, 400, 300);
            stage.setTitle("Game Over");
            stage.setScene(scene);
            stage.show();
        });
    }
}

