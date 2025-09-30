package models;

import javafx.beans.property.*;

public class Post {
    private StringProperty postId;       // Unique ID for the post
    private StringProperty userId;       // ID of the user who created the post
    private StringProperty content;      // Content of the post
    private IntegerProperty likes;       // Number of likes on the post
    private IntegerProperty comments;    // Number of comments on the post

    // Constructor
    public Post(String postId, String userId, String content, int likes, int comments) {
        this.postId = new SimpleStringProperty(postId);
        this.userId = new SimpleStringProperty(userId);
        this.content = new SimpleStringProperty(content);
        this.likes = new SimpleIntegerProperty(likes);
        this.comments = new SimpleIntegerProperty(comments);
    }

    // Getters and Setters for postId
    public String getPostId() {
        return postId.get();
    }

    public void setPostId(String postId) {
        this.postId.set(postId);
    }

    public StringProperty postIdProperty() {
        return postId;
    }

    // Getters and Setters for userId
    public String getUserId() {
        return userId.get();
    }

    public void setUserId(String userId) {
        this.userId.set(userId);
    }

    public StringProperty userIdProperty() {
        return userId;
    }

    // Getters and Setters for content
    public String getContent() {
        return content.get();
    }

    public void setContent(String content) {
        this.content.set(content);
    }

    public StringProperty contentProperty() {
        return content;
    }

    // Getters and Setters for likes
    public int getLikes() {
        return likes.get();
    }

    public void setLikes(int likes) {
        this.likes.set(likes);
    }

    public IntegerProperty likesProperty() {
        return likes;
    }

    // Getters and Setters for comments
    public int getComments() {
        return comments.get();
    }

    public void setComments(int comments) {
        this.comments.set(comments);
    }

    public IntegerProperty commentsProperty() {
        return comments;
    }
}
