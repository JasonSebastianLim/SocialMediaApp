package views;

import controllers.AdminController;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import models.Post;

public class AdminView {

    private Stage stage;
    private AdminController adminController;
    private TableView<Post> tableView;

    public AdminView(Stage stage) { // Accept Stage as a parameter
        this.stage = stage;          // Initialize the stage
        this.adminController = new AdminController();
    }

    public void start() {
        stage.setTitle("Admin View - Manage Posts");

        // TableView Setup
        tableView = new TableView<>();
        setupTableView();

        // Delete Button
        Button deleteButton = new Button("Delete Selected Post");
        deleteButton.setOnAction(e -> deleteSelectedPost());

        HBox buttonBox = new HBox(10, deleteButton);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(10));

        // Layout
        VBox layout = new VBox(10, tableView, buttonBox);
        layout.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setCenter(layout);

        // Scene
        Scene scene = new Scene(root, 700, 400);
        stage.setScene(scene);
        stage.show();

        // Load data
        loadData();
    }

    private void setupTableView() {
        TableColumn<Post, String> postIdColumn = new TableColumn<>("Post ID");
        postIdColumn.setCellValueFactory(cellData -> cellData.getValue().postIdProperty());

        TableColumn<Post, String> userIdColumn = new TableColumn<>("User ID");
        userIdColumn.setCellValueFactory(cellData -> cellData.getValue().userIdProperty());

        TableColumn<Post, String> contentColumn = new TableColumn<>("Content");
        contentColumn.setCellValueFactory(cellData -> cellData.getValue().contentProperty());

        TableColumn<Post, Number> likesColumn = new TableColumn<>("Likes");
        likesColumn.setCellValueFactory(cellData -> cellData.getValue().likesProperty());

        TableColumn<Post, Number> commentsColumn = new TableColumn<>("Comments");
        commentsColumn.setCellValueFactory(cellData -> cellData.getValue().commentsProperty());

        tableView.getColumns().addAll(postIdColumn, userIdColumn, contentColumn, likesColumn, commentsColumn);
    }

    private void loadData() {
        ObservableList<Post> posts = adminController.getPosts();
        tableView.setItems(posts);
    }

    private void deleteSelectedPost() {
        Post selectedPost = tableView.getSelectionModel().getSelectedItem();
        if (selectedPost != null) {
            boolean success = adminController.deletePost(selectedPost.getPostId());
            if (success) {
                loadData(); 
                showAlert(Alert.AlertType.INFORMATION, "Success", "Post deleted successfully.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete the post.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a post to delete.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
