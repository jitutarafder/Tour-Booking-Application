package com.example.travel_app;

import com.example.travel_app.services.DatabaseService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Initialize the database on application start
        DatabaseService.initializeDatabase();

        Parent root = FXMLLoader.load(getClass().getResource("LoginView.fxml"));
        Scene scene = new Scene(root, 800, 600);
        scene.getStylesheets().add(String.valueOf(getClass().getResource("styles.css")));

        primaryStage.setTitle("Travel Booking Application");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}