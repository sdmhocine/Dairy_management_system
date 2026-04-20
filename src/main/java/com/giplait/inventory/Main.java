package com.giplait.inventory;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.InputStream;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // 1. Création du Splash Screen
        Stage splashStage = new Stage();
        VBox splashLayout = new VBox(15);
        splashLayout.setAlignment(Pos.CENTER);
        splashLayout.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-border-color: #2980b9; -fx-border-width: 2;");

        // Tentative de chargement de l'image "Splash de lait"
        try {
            InputStream is = getClass().getResourceAsStream("/com/giplait/images/splash.png");
            if (is != null) {
                Image img = new Image(is);
                ImageView splashView = new ImageView(img);
                splashView.setFitWidth(500); // Taille adaptée pour l'image
                splashView.setPreserveRatio(true);
                splashLayout.getChildren().add(splashView);
            } else {
                // Si l'image manque, on met un texte pour ne pas bloquer l'utilisateur
                Label loadingLabel = new Label("Chargement du Système GIPLAIT...");
                loadingLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #2c3e50; -fx-font-weight: bold;");
                splashLayout.getChildren().add(loadingLabel);
                System.err.println("⚠️ Image /com/giplait/images/splash.png introuvable !");
            }
        } catch (Exception e) {
            System.err.println("Erreur Splash: " + e.getMessage());
        }

        Scene splashScene = new Scene(splashLayout);
        splashScene.setFill(Color.TRANSPARENT);
        splashStage.setScene(splashScene);
        splashStage.initStyle(StageStyle.UNDECORATED); // Pas de bordures Windows
        splashStage.centerOnScreen();
        splashStage.show();

        // 2. Chargement de l'application principale en arrière-plan
        new Thread(() -> {
            try {
                // On laisse le splash visible 2.5 secondes
                Thread.sleep(2500);

                // Chargement du FXML de Login
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/giplait/fxml/login.fxml"));
                Parent root = loader.load();

                // Retour sur le Thread UI pour afficher la fenêtre
                Platform.runLater(() -> {
                    Scene mainScene = new Scene(root, 1000, 700);

                    // Chargement de l'icône de l'application
                    try {
                        InputStream iconStream = getClass().getResourceAsStream("/com/giplait/images/giplait.png");
                        if (iconStream != null) {
                            primaryStage.getIcons().add(new Image(iconStream));
                        }
                    } catch (Exception e) {
                        System.err.println("Icône introuvable.");
                    }

                    primaryStage.setTitle("GIPLAIT Saïda - Gestion d'Inventaire");
                    primaryStage.setScene(mainScene);
                    primaryStage.centerOnScreen();

                    splashStage.close(); // On ferme le lait
                    primaryStage.show();  // On ouvre le login
                });

            } catch (Exception e) {
                Platform.runLater(() -> {
                    System.err.println("Erreur critique au démarrage : " + e.getMessage());
                    e.printStackTrace();
                });
            }
        }).start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}