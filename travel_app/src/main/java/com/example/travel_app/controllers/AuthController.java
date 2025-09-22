package com.example.travel_app.controllers;

import com.example.travel_app.models.User;
import com.example.travel_app.services.AuthService;
import com.example.travel_app.utils.SceneUtil;
import com.example.travel_app.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AuthController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField regUsernameField;
    @FXML private PasswordField regPasswordField;
    @FXML private TextField regEmailField;

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Input Error", "Username and password cannot be empty.", Alert.AlertType.ERROR);
            return;
        }
        User user = AuthService.authenticate(username, password);
        if (user != null) {
            SessionManager.getInstance().setCurrentUser(user);
            Stage stage = (Stage) usernameField.getScene().getWindow();
            switch (user.getRole()) {
                case "admin":
                    showAlert("Login Successful", "Admin login successful. Dashboard not implemented.", Alert.AlertType.INFORMATION);
                    break;
                case "organizer":
                    SceneUtil.changeScene(stage, "OrganizerDashboard.fxml", "Organizer Dashboard");
                    break;
                default: // "user"
                    SceneUtil.changeScene(stage, "BrowsePackages.fxml", "Browse Packages");
                    break;
            }
        } else {
            showAlert("Login Failed", "Invalid username or password.", Alert.AlertType.ERROR);
        }
    }

    @FXML private void handleUserRegister() { registerNewUser("user"); }
    @FXML private void handleOrganizerRegister() { registerNewUser("organizer"); }

    private void registerNewUser(String role) {
        String username = regUsernameField.getText();
        String password = regPasswordField.getText();
        String email = regEmailField.getText();
        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            showAlert("Input Error", "All fields are required.", Alert.AlertType.ERROR);
            return;
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setEmail(email);
        if (AuthService.register(user, role)) {
            showAlert("Registration Successful", "Account created as " + role + ". Please log in.", Alert.AlertType.INFORMATION);
            switchToLogin();
        } else {
            showAlert("Registration Failed", "Username might already exist.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void switchToLogin() {
        Stage stage = (Stage) regUsernameField.getScene().getWindow();
        SceneUtil.changeScene(stage, "LoginView.fxml", "Login");
    }

    @FXML
    private void switchToUserRegister() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        SceneUtil.changeScene(stage, "Signup.fxml", "User Signup");
    }

    @FXML
    private void switchToOrganizerRegister() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        SceneUtil.changeScene(stage, "OrganizerSignup.fxml", "Organizer Signup");
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}