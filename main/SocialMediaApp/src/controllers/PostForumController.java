package controllers;

import Database.DatabaseConnection;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PostForumController {

    private Stage stage;
    private String userId;

    public PostForumController(Stage stage, String userId) {
        this.stage = stage;
        this.userId = userId;
    }

    public void start() {
        Stage postStage = new Stage();
        postStage.setTitle("Create a New Post");

        Label titleLabel = new Label("New Post");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextArea contentArea = new TextArea();
        contentArea.setPromptText("Write your post content here...");

        Button submitButton = new Button("Submit");
        submitButton.setOnAction(e -> {
            String content = contentArea.getText().trim();
            if (!content.isEmpty()) {
                if (addPostToDatabase(content)) {
                    showInformation("Post Added", "Your post has been successfully created.");
                    postStage.close();
                } else {
                    showError("Error", "An error occurred while adding your post.");
                }
            } else {
                showWarning("Empty Content", "Post content cannot be empty.");
            }
        });

        VBox layout = new VBox(10, titleLabel, contentArea, submitButton);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-padding: 20;");

        Scene scene = new Scene(layout, 400, 300);
        postStage.setScene(scene);
        postStage.initModality(Modality.APPLICATION_MODAL); // Block other windows until closed
        postStage.showAndWait();
    }

    private boolean addPostToDatabase(String content) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            // Generate new PostID
            String query = "SELECT MAX(postID) FROM posts";
            PreparedStatement stmt = connection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            String newPostId;
            if (rs.next() && rs.getString(1) != null) {
                String lastPostId = rs.getString(1);
                int nextId = Integer.parseInt(lastPostId.substring(2)) + 1;
                newPostId = "PO" + String.format("%03d", nextId);
            } else {
                newPostId = "PO001";
            }

            // Insert new post into the database
            String insertQuery = "INSERT INTO posts (postID, userID, content, likes, comments) VALUES (?, ?, ?, 0, 0)";
            PreparedStatement insertStmt = connection.prepareStatement(insertQuery);
            insertStmt.setString(1, newPostId);
            insertStmt.setString(2, userId);
            insertStmt.setString(3, content);
            insertStmt.executeUpdate();

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void showInformation(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showWarning(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
