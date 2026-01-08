package com.example.chatai.model;

import java.util.UUID;

public class Message {
    private String id;
    private String text;
    private boolean isUser;
    private long timestamp;

    public Message(String text, boolean isUser) {
        this.id = UUID.randomUUID().toString();
        this.text = text;
        this.isUser = isUser;
        this.timestamp = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public boolean isUser() { return isUser; }
    public long getTimestamp() { return timestamp; }
}