package controllers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.Period;

import Database.DatabaseConnection;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import models.User;

public class RegisterController {
    private Connection conn;

    public RegisterController() {
        this.conn = DatabaseConnection.getConnection();
    }

    public boolean handleRegister(String email, String username, String password, String conPass, LocalDate dob) {

        if (email.isEmpty() || username.isEmpty() || password.isEmpty() || conPass.isEmpty()) {
            showAlert("Warning", "All fields must be filled!");
            return false;
        }

        if (username.length() <= 5) {
            showAlert("Warning", "Username must be longer than 5 characters.");
            return false;
        }

        if (!isUsernameUnique(username)) {
            showAlert("Warning", "Username must be unique.");
            return false;
        }

        if (!email.contains("@")) {
            showAlert("Warning", "Email must contain '@'.");
            return false;
        }

        if (!isEmailUnique(email)) {
            showAlert("Warning", "Email must be unique.");
            return false;
        }

        if (password.length() <= 8) {
            showAlert("Warning", "Password must be more than 8 characters.");
            return false;
        }

        if (!password.matches("[a-zA-Z0-9]+")) {
            showAlert("Warning", "Password must be alphanumeric.");
            return false;
        }

        if (!password.equals(conPass)) {
            showAlert("Warning", "Password must match.");
            return false;
        }

        int age = calculateAge(dob);
        if (age <= 18) {
            showAlert("Warning", "You must be older than 18 years.");
            return false;
        }

        String generatedUserId = generateUserId();
        String role = assignRole(email, username, password);


        User user = new User(generatedUserId, email, username, password, role);

 
        if (registerUser(user)) {
            System.out.println("User registered and saved to the database successfully!");
            return true;
        } else {
            System.out.println("Failed to save user to the database.");
            return false;
        }
    }

    private String generateUserId() {
        String query = "SELECT MAX(userId) FROM users WHERE userId LIKE 'US%'";
        String userId = null;

        try (Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                String lastUserId = rs.getString(1); 
                if (lastUserId != null) {
                    int idNumber = Integer.parseInt(lastUserId.substring(2)) + 1;
                    userId = "US" + String.format("%03d", idNumber);
                } else {
                    userId = "US001"; 
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return userId;
    }

    private int calculateAge(LocalDate dateOfBirth) {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    private boolean isUsernameUnique(String username) {
        String query = "SELECT * FROM users WHERE username = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            return !rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Database connection error!");
            return false;
        }
    }

    private boolean isEmailUnique(String email) {
        String query = "SELECT * FROM users WHERE email = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            return !rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Database connection error!");
            return false;
        }
    }

    private String assignRole(String email, String username, String password) {
        
        if (email.equals("email@gmail.com") && username.equals("admin") && password.equals("admin1234")) {
            return "admin";
        } else {
            return "user";
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private boolean registerUser(User user) {
        String query = "INSERT INTO users (userId, email, username, password, dob, role) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, user.getUserID());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getUsername());
            stmt.setString(4, user.getPassword());
            stmt.setObject(5, user.getDob());
            stmt.setString(6, user.getRole());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                showAlert("Error", "Email or Username already exists.");
            } else {
                e.printStackTrace();
                showAlert("Error", "Database error: " + e.getMessage());
            }
            return false;
        }
    }
}