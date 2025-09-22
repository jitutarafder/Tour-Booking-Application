package com.example.travel_app.utils;

import com.example.travel_app.MainApp;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

public class SceneUtil {

    /**
     * Changes the current scene in the given stage.
     * @param stage The primary stage of the application.
     * @param fxmlPath The path to the new FXML file, relative to the resources root.
     * @param title The title for the new scene.
     */
    public static void changeScene(Stage stage, String fxmlPath, String title) {
        try {
            // Verify parameters are not null
            Objects.requireNonNull(stage, "Stage cannot be null");
            Objects.requireNonNull(fxmlPath, "FXML path cannot be null");

            // Load FXML with proper resource checking
            URL fxmlUrl = MainApp.class.getResource(fxmlPath);
            Objects.requireNonNull(fxmlUrl, "FXML file not found: " + fxmlPath);
            Parent root = FXMLLoader.load(fxmlUrl);

            // Create a new scene or use the existing one to set the root
            Scene scene = stage.getScene();
            if (scene == null) {
                scene = new Scene(root, 800, 600); // Default size for the first scene
                stage.setScene(scene);
            } else {
                stage.getScene().setRoot(root);
            }

            // Apply stylesheet if it's not already applied
            URL cssUrl = MainApp.class.getResource("styles.css");
            if (cssUrl != null) {
                if (scene.getStylesheets().isEmpty()) {
                    scene.getStylesheets().add(cssUrl.toExternalForm());
                }
            } else {
                System.err.println("Warning: styles.css not found.");
            }


            stage.setTitle(title);
            stage.show();

        } catch (IOException e) {
            System.err.println("Failed to load FXML: " + fxmlPath);
            e.printStackTrace();
        }
    }
}