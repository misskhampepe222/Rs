package com.example.rs;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.animation.*;
import javafx.util.Duration;
import javafx.stage.Stage;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextField newUsernameField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;
    @FXML private Button actionButton;
    @FXML private VBox loginBox;
    @FXML private TabPane tabPane;

    // Simple in-memory user database (username -> password)
    private Map<String, User> userDatabase = new HashMap<>();

    // Inner class to store user information
    private static class User {
        String fullName;
        String email;
        String password;

        User(String fullName, String email, String password) {
            this.fullName = fullName;
            this.email = email;
            this.password = password;
        }
    }

    @FXML
    public void initialize() {
        // Add default admin user
        userDatabase.put("admin", new User("Administrator", "admin@gourmethaven.com", "admin"));

        // Add glow effect to login box
        DropShadow dropShadow = new DropShadow();
        dropShadow.setColor(Color.web("#D4AF37"));
        dropShadow.setRadius(20);
        dropShadow.setOffsetX(0);
        dropShadow.setOffsetY(0);
        loginBox.setEffect(dropShadow);

        // Add animation to action button
        addButtonAnimation(actionButton);

        // Add tab change listener
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab.getText().equals("LOGIN")) {
                actionButton.setText("LOGIN");
                clearFields();
                errorLabel.setText("");
            } else {
                actionButton.setText("REGISTER");
                clearFields();
                errorLabel.setText("");
            }
        });

        // Add focus effects for all fields
        setupFocusEffects();

        // Welcome animation
        FadeTransition ft = new FadeTransition(Duration.millis(1000), loginBox);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    private void setupFocusEffects() {
        // Login fields
        addFocusEffect(usernameField);
        addFocusEffect(passwordField);

        // Register fields
        addFocusEffect(fullNameField);
        addFocusEffect(emailField);
        addFocusEffect(newUsernameField);
        addFocusEffect(newPasswordField);
        addFocusEffect(confirmPasswordField);
    }

    private void addFocusEffect(TextField field) {
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                field.setStyle("-fx-background-color: white; -fx-border-color: #D4AF37; -fx-border-width: 2; -fx-border-radius: 5; -fx-background-radius: 5;");
            } else {
                field.setStyle("-fx-background-color: white; -fx-border-color: #2C3E50; -fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5;");
            }
        });
    }

    private void addFocusEffect(PasswordField field) {
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                field.setStyle("-fx-background-color: white; -fx-border-color: #D4AF37; -fx-border-width: 2; -fx-border-radius: 5; -fx-background-radius: 5;");
            } else {
                field.setStyle("-fx-background-color: white; -fx-border-color: #2C3E50; -fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5;");
            }
        });
    }

    private void addButtonAnimation(Button button) {
        button.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), button);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();

            button.setStyle("-fx-background-color: derive(#D4AF37, 20%); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;");
        });

        button.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), button);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();

            button.setStyle("-fx-background-color: #D4AF37; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;");
        });
    }

    @FXML
    private void handleAction() {
        if (tabPane.getSelectionModel().getSelectedItem().getText().equals("LOGIN")) {
            handleLogin();
        } else {
            handleRegister();
        }
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        // Validation
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password!");
            errorLabel.setTextFill(Color.RED);
            shakeNode(loginBox);
            return;
        }

        // Check credentials
        User user = userDatabase.get(username);
        if (user != null && user.password.equals(password)) {
            // Success animation
            errorLabel.setText("✓ Login Successful! Welcome " + user.fullName + "!");
            errorLabel.setTextFill(Color.web("#28A745"));

            PauseTransition pause = new PauseTransition(Duration.seconds(1));
            pause.setOnFinished(e -> navigateToMain());
            pause.play();
        } else {
            errorLabel.setText("✗ Invalid username or password!");
            errorLabel.setTextFill(Color.RED);
            shakeNode(loginBox);
            passwordField.clear();
            passwordField.requestFocus();
        }
    }

    private void handleRegister() {
        String fullName = fullNameField.getText();
        String email = emailField.getText();
        String username = newUsernameField.getText();
        String password = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validation
        if (fullName.isEmpty() || email.isEmpty() || username.isEmpty() ||
                password.isEmpty() || confirmPassword.isEmpty()) {
            errorLabel.setText("Please fill in all fields!");
            errorLabel.setTextFill(Color.RED);
            shakeNode(loginBox);
            return;
        }

        // Email validation
        if (!isValidEmail(email)) {
            errorLabel.setText("Please enter a valid email address!");
            errorLabel.setTextFill(Color.RED);
            shakeNode(loginBox);
            return;
        }

        // Password match validation
        if (!password.equals(confirmPassword)) {
            errorLabel.setText("Passwords do not match!");
            errorLabel.setTextFill(Color.RED);
            shakeNode(loginBox);
            newPasswordField.clear();
            confirmPasswordField.clear();
            newPasswordField.requestFocus();
            return;
        }

        // Password strength validation (minimum 6 characters)
        if (password.length() < 6) {
            errorLabel.setText("Password must be at least 6 characters long!");
            errorLabel.setTextFill(Color.RED);
            shakeNode(loginBox);
            return;
        }

        // Check if username already exists
        if (userDatabase.containsKey(username)) {
            errorLabel.setText("Username already exists! Please choose another.");
            errorLabel.setTextFill(Color.RED);
            shakeNode(loginBox);
            newUsernameField.clear();
            newUsernameField.requestFocus();
            return;
        }

        // Check if email already registered (simple check)
        for (User user : userDatabase.values()) {
            if (user.email.equalsIgnoreCase(email)) {
                errorLabel.setText("Email already registered!");
                errorLabel.setTextFill(Color.RED);
                shakeNode(loginBox);
                return;
            }
        }

        // Register new user
        userDatabase.put(username, new User(fullName, email, password));

        // Success message
        errorLabel.setText("✓ Registration Successful! You can now login.");
        errorLabel.setTextFill(Color.web("#28A745"));

        // Clear registration fields
        clearFields();

        // Switch to login tab after successful registration
        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(e -> {
            tabPane.getSelectionModel().select(0); // Switch to login tab
            usernameField.setText(username); // Pre-fill username
            errorLabel.setText(""); // Clear message
        });
        pause.play();
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email).matches();
    }

    private void clearFields() {
        // Clear login fields
        usernameField.clear();
        passwordField.clear();

        // Clear registration fields
        if (fullNameField != null) fullNameField.clear();
        if (emailField != null) emailField.clear();
        if (newUsernameField != null) newUsernameField.clear();
        if (newPasswordField != null) newPasswordField.clear();
        if (confirmPasswordField != null) confirmPasswordField.clear();
    }

    private void shakeNode(VBox node) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(100), node);
        tt.setFromX(0);
        tt.setToX(10);
        tt.setCycleCount(6);
        tt.setAutoReverse(true);
        tt.play();
    }

    private void navigateToMain() {
        try {
            Stage stage = (Stage) usernameField.getScene().getWindow();
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("hello-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 800, 600);
            stage.setTitle("Gourmet Haven Restaurant POS - Welcome " +
                    userDatabase.get(usernameField.getText()).fullName);
            stage.setScene(scene);
            stage.centerOnScreen();

            // Fade transition for new scene
            FadeTransition ft = new FadeTransition(Duration.millis(500), scene.getRoot());
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.play();

        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert("Error", "Could not load main application!");
        }
    }

    @FXML
    private void handleCancel() {
        Stage stage = (Stage) loginBox.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}