package controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import models.Post;
import views.UserHomeView;
import Database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class HomeController {
    private Stage primaryStage;


    public void displayUserHome(Stage primaryStage, String username, String userId) {
        this.primaryStage = primaryStage;

        // Fetch posts from the database
        ObservableList<Post> posts = fetchPosts();

        // Initialize and start the UserHomeView with user details and posts
        UserHomeView userHomeView = new UserHomeView(primaryStage, username, userId);
        userHomeView.start(posts);
    }

    private ObservableList<Post> fetchPosts() {
        ObservableList<Post> posts = FXCollections.observableArrayList();

        try (Connection connection = DatabaseConnection.getConnection()) {
        	String query = "SELECT PostID, UserID, Content, LikesCount, CommentsCount FROM posts";
            PreparedStatement preparedStatement = connection.prepareStatement(query);

            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                String postId = resultSet.getString("PostID");
                String userId = resultSet.getString("UserID");
                String content = resultSet.getString("Content");
                int likes = resultSet.getInt("LikesCount");
                int comments = resultSet.getInt("CommentsCount");

                posts.add(new Post(postId, userId, content, likes, comments));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return posts;
    }
}
