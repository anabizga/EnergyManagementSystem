package com.example.demo.dtos;

public class AdminClientMessage {
    private String userId;
    private String content;
    private boolean fromAdmin;

    public AdminClientMessage() {
    }

    public AdminClientMessage(String userId, String content, boolean fromAdmin) {
        this.userId = userId;
        this.content = content;
        this.fromAdmin = fromAdmin;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isFromAdmin() {
        return fromAdmin;
    }

    public void setFromAdmin(boolean fromAdmin) {
        this.fromAdmin = fromAdmin;
    }
}
