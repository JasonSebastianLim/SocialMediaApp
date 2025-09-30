package views;

import controllers.LoginController;
import controllers.RegisterController;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import java.time.LocalDate;

public class RegisterView extends Application {

    private RegisterController controller = new RegisterController();

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("User Registration");

        // Create GridPane
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        // Email Label and TextField
        Label emailLabel = new Label("Email:");
        GridPane.setConstraints(emailLabel, 0, 0);
        TextField emailField = new TextField();
        GridPane.setConstraints(emailField, 1, 0);

        // Username Label and TextField
        Label usernameLabel = new Label("Username:");
        GridPane.setConstraints(usernameLabel, 0, 1);
        TextField usernameField = new TextField();
        GridPane.setConstraints(usernameField, 1, 1);

        // Password Label and PasswordField
        Label passwordLabel = new Label("Password:");
        GridPane.setConstraints(passwordLabel, 0, 2);
        PasswordField passwordField = new PasswordField();
        GridPane.setConstraints(passwordField, 1, 2);

        // Confirm Password Label and PasswordField
        Label conPassLabel = new Label("Confirm Password:");
        GridPane.setConstraints(conPassLabel, 0, 3);
        PasswordField conPassField = new PasswordField();
        GridPane.setConstraints(conPassField, 1, 3);

        // Date of Birth Label and DatePicker
        Label dobLabel = new Label("Date of Birth:");
        GridPane.setConstraints(dobLabel, 0, 4);
        DatePicker dobPicker = new DatePicker();
        GridPane.setConstraints(dobPicker, 1, 4);

        // Register Button
        Button registerButton = new Button("Register");
        GridPane.setConstraints(registerButton, 1, 5);

        // Hyperlink to Login Page
        Hyperlink loginLink = new Hyperlink("Already have an account? Login here.");
        GridPane.setConstraints(loginLink, 1, 6);
        loginLink.setOnAction(event -> {
            new LoginController(primaryStage); // Navigate to LoginView
        });


        // Event Handler for Register Button
        registerButton.setOnAction(event -> {
            String email = emailField.getText();
            String username = usernameField.getText();
            String password = passwordField.getText();
            String conPass = conPassField.getText();
            LocalDate dob = dobPicker.getValue();

            boolean success = controller.handleRegister(email, username, password, conPass, dob);

            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Registration Successful", "User registered successfully!");
                clearFields(emailField, usernameField, passwordField, conPassField, dobPicker);
            }
        });

        // Add components to grid
        grid.getChildren().addAll(emailLabel, emailField, usernameLabel, usernameField, passwordLabel, passwordField,
                                  conPassLabel, conPassField, dobLabel, dobPicker, registerButton, loginLink);

        // Set scene and show stage
        Scene scene = new Scene(grid, 400, 350);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearFields(TextField emailField, TextField usernameField, PasswordField passwordField,
                             PasswordField conPassField, DatePicker dobPicker) {
        emailField.clear();
        usernameField.clear();
        passwordField.clear();
        conPassField.clear();
        dobPicker.setValue(null);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
