package com.c044.todolist;
public class Task {
    private String id;
    private String description;
    private String priority;

    // A no-argument constructor is required for Firebase.
    public Task() {
    }

    // Constructor for creating new tasks
    public Task(String id, String description, String priority) {
        this.id = id;
        this.description = description;
        this.priority = priority;
    }

    // --- GETTERS ---
    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public String getPriority() {
        return priority;
    }

    // --- SETTERS ---
    public void setId(String id) {
        this.id = id;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }
}