package views;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import Database.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import jfxtras.labs.scene.control.window.Window;
import models.Post;

public class UserHomeView {

    private Stage stage;
    private String loggedInUser;
    private String loggedInUserId;
    private TableView<Post> postTable;


    public UserHomeView(Stage stage, String loggedInUser, String loggedInUserId) {
        this.stage = stage;
        this.loggedInUser = loggedInUser;
        this.loggedInUserId = loggedInUserId;
    }

    public void start(ObservableList<Post> posts) {
        stage.setTitle("Forum");

        // Menu Bar
        MenuBar menuBar = new MenuBar();
        Menu menu = new Menu("Action");
        
        MenuItem postThreadMenuItem = new MenuItem("PostThread");
        postThreadMenuItem.setOnAction(e -> {
            System.out.println("Navigating to PostThread...");
            new PostThread(stage, loggedInUser, loggedInUserId, () -> {
                ObservableList<Post> updatedPosts = loadPostsFromDatabase();
                postTable.setItems(updatedPosts);
            }).show(); // Call show() to display the UI
        });


        menu.getItems().add(postThreadMenuItem);

        menuBar.getMenus().add(menu);

        // Welcome Label
        Label welcomeLabel = new Label("Hello, " + loggedInUser);
        welcomeLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        // TableView for Posts
        postTable = new TableView<>();

        // Define Table Columns
        TableColumn<Post, String> postIdColumn = new TableColumn<>("Post ID");
        postIdColumn.setCellValueFactory(cellData -> cellData.getValue().postIdProperty());

        TableColumn<Post, String> userIdColumn = new TableColumn<>("User ID");
        userIdColumn.setCellValueFactory(cellData -> cellData.getValue().userIdProperty());

        TableColumn<Post, String> contentColumn = new TableColumn<>("Content");
        contentColumn.setCellValueFactory(cellData -> cellData.getValue().contentProperty());

        TableColumn<Post, Integer> likesColumn = new TableColumn<>("Likes");
        likesColumn.setCellValueFactory(cellData -> cellData.getValue().likesProperty().asObject());

        TableColumn<Post, Integer> commentsColumn = new TableColumn<>("Comments");
        commentsColumn.setCellValueFactory(cellData -> cellData.getValue().commentsProperty().asObject());

        postTable.getColumns().addAll(postIdColumn, userIdColumn, contentColumn, likesColumn, commentsColumn);

        // Populate TableView
        postTable.setItems(posts);

        // Like/Unlike Button
        Button likeButton = new Button("Like");
        likeButton.setOnAction(e -> {
            Post selectedPost = postTable.getSelectionModel().getSelectedItem();
            if (selectedPost != null) {
                toggleLike(selectedPost);
            } else {
                showWarning("No Post Selected", "Please select a post to like or unlike.");
            }
        });

        // Add Comment Button
        Button commentButton = new Button("Comment");
        commentButton.setOnAction(e -> {
            Post selectedPost = postTable.getSelectionModel().getSelectedItem();
            if (selectedPost != null) {
                if (openAddCommentWindow(selectedPost)) {
                    ObservableList<Post> updatedPosts = loadPostsFromDatabase();
                    postTable.setItems(updatedPosts);
                }
            } else {
                showWarning("No Post Selected", "Please select a post to comment on.");
            }
        });


        // View Comments Button
        Button viewCommentsButton = new Button("View Comments");
        viewCommentsButton.setOnAction(e -> {
            Post selectedPost = postTable.getSelectionModel().getSelectedItem();
            if (selectedPost != null) {
                openViewCommentsWindow(selectedPost);
            } else {
                showWarning("No Post Selected", "Please select a post to view comments.");
            }
        });


        // Button Layout
        HBox buttonBox = new HBox(10, likeButton, commentButton, viewCommentsButton);
        buttonBox.setAlignment(Pos.CENTER);

        // Layout
        VBox vbox = new VBox(10, welcomeLabel, postTable, buttonBox);
        BorderPane layout = new BorderPane();
        layout.setTop(menuBar);
        layout.setCenter(vbox);

        // Scene
        Scene scene = new Scene(layout, 800, 600);
        stage.setScene(scene);
        stage.show();
    }
    
    public ObservableList<Post> loadPostsFromDatabase() {
        ObservableList<Post> posts = FXCollections.observableArrayList();
        try (Connection connection = DatabaseConnection.getConnection()) {
            String query = "SELECT * FROM posts";
            PreparedStatement stmt = connection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                posts.add(new Post(
                    rs.getString("PostID"),
                    rs.getString("UserID"),
                    rs.getString("Content"),
                    rs.getInt("LikesCount"),  // Directly use the LikesCount from the database
                    rs.getInt("CommentsCount")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error", "Failed to load posts.");
        }
        return posts;
    }




    private void toggleLike(Post post) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            String checkQuery = "SELECT * FROM likes WHERE userID = ? AND postID = ?";
            PreparedStatement checkStmt = connection.prepareStatement(checkQuery);
            checkStmt.setString(1, loggedInUserId);
            checkStmt.setString(2, post.getPostId());
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                // User has already liked the post - unlike it
                String deleteQuery = "DELETE FROM likes WHERE userID = ? AND postID = ?";
                PreparedStatement deleteStmt = connection.prepareStatement(deleteQuery);
                deleteStmt.setString(1, loggedInUserId);
                deleteStmt.setString(2, post.getPostId());
                deleteStmt.executeUpdate();
                
                updateLikesCount(post.getPostId(), connection);
                showInformation("Unliked", "You have unliked the post.");
            } else {
                // Like the post
                String insertQuery = "INSERT INTO likes (userID, postID, LikedAt) VALUES (?, ?, NOW())";
                PreparedStatement insertStmt = connection.prepareStatement(insertQuery);
                insertStmt.setString(1, loggedInUserId);
                insertStmt.setString(2, post.getPostId());
                insertStmt.executeUpdate();
                
                updateLikesCount(post.getPostId(), connection);
                showInformation("Liked", "You have liked the post.");
            }

            // Refresh the post table with updated data
            ObservableList<Post> updatedPosts = loadPostsFromDatabase();
            postTable.setItems(updatedPosts);

        } catch (Exception e) {
            e.printStackTrace();
            showError("Error", "An error occurred while toggling the like.");
        }
    }

    
    private void updateLikesCount(String postId, Connection connection) {
        try {
            String countQuery = "SELECT COUNT(*) FROM likes WHERE postID = ?";
            PreparedStatement stmt = connection.prepareStatement(countQuery);
            stmt.setString(1, postId);
            ResultSet rs = stmt.executeQuery();
            
            int likeCount = 0;
            if (rs.next()) {
                likeCount = rs.getInt(1);
                System.out.println("Likes Count after query: " + likeCount);
            } else {
                System.err.println("No result from likes count query.");
            }

            String updateLikesCount = "UPDATE posts SET LikesCount = ? WHERE PostID = ?";
            PreparedStatement updateStmt = connection.prepareStatement(updateLikesCount);
            updateStmt.setInt(1, likeCount);
            updateStmt.setString(2, postId);
            int rowsAffected = updateStmt.executeUpdate();

            System.out.println("Rows affected in updating LikesCount: " + rowsAffected);
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error", "Failed to update likes count.");
        }
    }




    private boolean openAddCommentWindow(Post post) {
        if (post == null) {
            System.out.println("Post is null, cannot open Add Comment window.");
            return false;
        }

        // Create and configure the JFXtras window for adding a comment
        Window addCommentWindow = new Window("Add Comment");
        addCommentWindow.setPrefSize(400, 300);
        addCommentWindow.setResizableWindow(false);

        Label postLabel = new Label("Comment on Post:");
        Label postContent = new Label("\"" + post.getContent() + "\"");

        TextArea commentArea = new TextArea();
        commentArea.setPromptText("Write your comment here...");
        commentArea.setPrefRowCount(4);

        Button submitButton = new Button("Submit");
        submitButton.setOnAction(event -> {
            String comment = commentArea.getText().trim();
            if (!comment.isEmpty()) {
                if (addCommentToDatabase(post, comment)) {
                    showInformation("Comment Added", "Your comment has been successfully added.");
                    addCommentWindow.close();
                } else {
                    showError("Error", "An error occurred while adding your comment.");
                }
            } else {
                showWarning("Empty Comment", "Comment cannot be empty.");
            }
        });

        VBox layout = new VBox(10, postLabel, postContent, commentArea, submitButton);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-padding: 20; -fx-background-color: #f8f8f8;");

        if (addCommentWindow.getContentPane() != null) {
            addCommentWindow.getContentPane().getChildren().clear();
            addCommentWindow.getContentPane().getChildren().add(layout);
        } else {
            return false; // Couldn't set up the UI properly
        }

        Scene popupScene = new Scene(addCommentWindow);
        Stage popupStage = new Stage();
        popupStage.setScene(popupScene);
        popupStage.setTitle("Add Comment");
        popupStage.initOwner(stage);
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.showAndWait();

        return true; // If we successfully displayed the window
    }


    private boolean addCommentToDatabase(Post post, String comment) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            String insertQuery = "INSERT INTO comments (postID, userID, CommentText) VALUES (?, ?, ?)";
            PreparedStatement stmt = connection.prepareStatement(insertQuery);
            stmt.setString(1, post.getPostId());
            stmt.setString(2, loggedInUserId);
            stmt.setString(3, comment);
            stmt.executeUpdate();

            // After successful insert, update the comments count for the post
            updateCommentsCount(post.getPostId(), connection);

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void updateCommentsCount(String postId, Connection connection) {
        try {
            String countQuery = "SELECT COUNT(*) FROM comments WHERE postID = ?";
            PreparedStatement stmt = connection.prepareStatement(countQuery);
            stmt.setString(1, postId);
            ResultSet rs = stmt.executeQuery();
            
            int commentsCount = 0;
            if (rs.next()) {
                commentsCount = rs.getInt(1);
            }

            String updateCommentsCount = "UPDATE posts SET CommentsCount = ? WHERE PostID = ?";
            PreparedStatement updateStmt = connection.prepareStatement(updateCommentsCount);
            updateStmt.setInt(1, commentsCount);
            updateStmt.setString(2, postId);
            updateStmt.executeUpdate();

            System.out.println("Comments count updated successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error", "Failed to update comments count.");
        }
    }


    private void openViewCommentsWindow(Post post) {
        Stage commentStage = new Stage();
        commentStage.initModality(Modality.APPLICATION_MODAL);
        commentStage.setTitle("Comments for Post ID: " + post.getPostId());

        ObservableList<String> comments = FXCollections.observableArrayList();
        try (Connection connection = DatabaseConnection.getConnection()) {
            String query = "SELECT u.username, c.CommentText " +
                           "FROM comments c " +
                           "JOIN users u ON c.userID = u.userID " +
                           "WHERE c.postID = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, post.getPostId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String username = rs.getString("username");
                String commentText = rs.getString("CommentText");
                comments.add(username + ": " + commentText); 
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error", "Failed to load comments.");
        }

        ListView<String> commentListView = new ListView<>(comments);
        commentListView.setPrefSize(400, 300);

        VBox layout = new VBox(10, new Label("Comments:"), commentListView);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new javafx.geometry.Insets(10));

        Scene scene = new Scene(layout);
        commentStage.setScene(scene);
        commentStage.show();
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
