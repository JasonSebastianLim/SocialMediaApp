package controllers;

import Database.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import models.Post;
import views.AdminView;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminController {

    private Connection conn;
    private AdminView adminView;

    public AdminController() {
        this.conn = DatabaseConnection.getConnection();
    }

    // Display Admin Home
    public void displayAdminHome(Stage primaryStage, String username, String userId) {
        this.adminView = new AdminView(primaryStage);
        primaryStage.setTitle("Admin Home - " + username);
        adminView.start();
    }

    // Fetch posts from the database
    public ObservableList<Post> getPosts() {
        ObservableList<Post> posts = FXCollections.observableArrayList();
        String query = "SELECT PostId, UserId, Content, LikesCount, CommentsCount FROM posts";

        try (PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String postId = rs.getString("PostId");
                String userId = rs.getString("UserId");
                String content = rs.getString("Content");
                int likes = rs.getInt("LikesCount");
                int comments = rs.getInt("CommentsCount");

                posts.add(new Post(postId, userId, content, likes, comments));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to fetch posts.");
        }

        return posts;
    }

    // Delete a post by its postId
    public boolean deletePost(String postId) {
        String query = "DELETE FROM posts WHERE postId = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, postId);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                showAlert("Success", "Post deleted successfully!");
                return true;
            } else {
                showAlert("Error", "Failed to delete post. Post not found.");
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Database error while deleting post.");
            return false;
        }
    }

    // Utility method to show alerts
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
