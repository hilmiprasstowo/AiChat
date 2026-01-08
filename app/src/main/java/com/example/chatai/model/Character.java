package com.example.chatai.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Character {
    private String id;
    private String name;
    private String description; // Backstory
    private String genre;
    private String personality;
    private String imageUri; // Store as string for now
    private List<Message> messages;

    public Character(String name, String description, String genre, String personality, String imageUri) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.description = description;
        this.genre = genre;
        this.personality = personality;
        this.imageUri = imageUri;
        this.messages = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getGenre() { return genre; }
    public String getPersonality() { return personality; }
    public String getImageUri() { return imageUri; }
    public List<Message> getMessages() { return messages; }

    public void addMessage(Message message) {
        messages.add(message);
    }
}