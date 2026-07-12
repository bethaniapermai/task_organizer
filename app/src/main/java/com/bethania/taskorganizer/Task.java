package com.bethania.taskorganizer;

public class Task {
    private int id;
    private String title;
    private String description;
    private String priority; // high, medium, low
    private boolean isDone;
    private String dueDate;
    private String category;
    private String createdAt;

    public Task() {}

    public Task(String title, String description, String priority,
                boolean isDone, String dueDate, String category, String createdAt) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.isDone = isDone;
        this.dueDate = dueDate;
        this.category = category;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public boolean isDone() { return isDone; }
    public void setDone(boolean done) { isDone = done; }
    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}