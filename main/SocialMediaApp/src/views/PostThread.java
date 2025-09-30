package views;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import Database.DatabaseConnection;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PostThread {

    private Stage stage;
    private String loggedInUser;
    private String loggedInUserId;
    private Runnable refreshTableCallback; 

    public PostThread(Stage stage, String loggedInUser, String loggedInUserId, Runnable refreshTableCallback) {
        this.stage = stage;
        this.loggedInUser = loggedInUser;
        this.loggedInUserId = loggedInUserId;
        this.refreshTableCallback = refreshTableCallback; 
    }

    public void show() {
        Stage postStage = new Stage();
        postStage.setTitle("Create New Post");

        TextArea postContentArea = new TextArea();
        postContentArea.setPromptText("Write your post here...");

        Button submitButton = new Button("Submit Post");
        submitButton.setOnAction(e -> {
            String content = postContentArea.getText().trim();
            if (!content.isEmpty()) {
                if (createPost(content)) {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION, "Post created successfully!");
                    alert.showAndWait();
                    postStage.close();
                    if (refreshTableCallback != null) {
                        refreshTableCallback.run(); 
                    }
                }
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Post content cannot be empty!");
                alert.showAndWait();
            }
        });

        VBox layout = new VBox(10, new Label("Create a New Post"), postContentArea, submitButton);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-padding: 20;");
        Scene scene = new Scene(layout, 400, 300);

        postStage.setScene(scene);
        postStage.initModality(Modality.APPLICATION_MODAL);
        postStage.showAndWait();
    }

    private boolean createPost(String content) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            String selectQuery = "SELECT MAX(PostID) FROM posts";
            PreparedStatement selectStmt = connection.prepareStatement(selectQuery);
            ResultSet rs = selectStmt.executeQuery();
            String lastPostId = rs.next() ? rs.getString(1) : "PO000";
            String newPostId = generateNextPostId(lastPostId);

            String insertQuery = "INSERT INTO posts (PostID, UserID, Content) VALUES (?, ?, ?)";
            PreparedStatement insertStmt = connection.prepareStatement(insertQuery);
            insertStmt.setString(1, newPostId);
            insertStmt.setString(2, loggedInUserId);
            insertStmt.setString(3, content);
            insertStmt.executeUpdate();

            return true; 

        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Error creating post: " + e.getMessage());
            alert.showAndWait();
            return false;
        }
    }

    private String generateNextPostId(String lastPostId) {
        int lastIdNumber = Integer.parseInt(lastPostId.substring(2));
        int newIdNumber = lastIdNumber + 1;
        return String.format("PO%03d", newIdNumber);
    }
}
