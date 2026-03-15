package com.example.rs;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        try {
            // Load login screen first
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("login.fxml"));
            Parent root = fxmlLoader.load();

            Scene scene = new Scene(root, 450, 600);
            stage.setTitle("misskay'foodies - Login");
            stage.setScene(scene);
            stage.show();

            System.out.println("✅ Login screen loaded from HelloApplication!");

        } catch (Exception e) {
            System.out.println("❌ Error loading login.fxml");
            e.printStackTrace();

            // Fallback to main screen if login fails
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 800, 600);
            stage.setTitle("misskay's foodies");
            stage.setScene(scene);
            stage.show();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}