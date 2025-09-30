package controllers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import Database.DatabaseConnection;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import views.LoginView;
import views.RegisterView;

public class LoginController {
    private LoginView loginView;
    private Stage primaryStage;

    public LoginController(Stage primaryStage) {
        this.primaryStage = primaryStage;

        loginView = new LoginView(primaryStage);
        loginView.getLoginButton().setOnAction(e -> handleLogin());
        loginView.getRegisterHyperlink().setOnAction(e -> navigateToRegisterView());
    }

    private void handleLogin() {
        String username = loginView.getUsernameField().getText();
        String password = loginView.getPasswordField().getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Please fill all fields.");
            return;
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            String query = "SELECT * FROM users WHERE Username = ? AND Password = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                String userId = resultSet.getString("UserID");
                String role = resultSet.getString("Role");

                System.out.println("Login Successful! Welcome, " + username + " with UserID: " + userId);

                if ("Admin".equalsIgnoreCase(role)) {
                    new AdminController().displayAdminHome(primaryStage, username, userId);
                } else {
                    new HomeController().displayUserHome(primaryStage, username, userId);
                }
            } else {
                showAlert("Invalid username or password. Please try again.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("An error occurred while processing your request.");
        }
    }

    private void navigateToRegisterView() {
        RegisterView registerView = new RegisterView();
        registerView.start(primaryStage); // Load the RegisterView
    }


    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
