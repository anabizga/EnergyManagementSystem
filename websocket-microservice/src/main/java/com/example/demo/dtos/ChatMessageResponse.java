package com.example.demo.dtos;

public class ChatMessageResponse {
    public String userId;
    public String response;

    public ChatMessageResponse() {}

    public ChatMessageResponse(String userId, String response) {
        this.userId = userId;
        this.response = response;
    }
}
