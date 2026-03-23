package com.example.reminder_assignment;

public class ReminderModel {
    private int id;
    private String title;
    private String description;
    private String time;
    private String location;
    private String category;

    public ReminderModel(int id, String title, String description, String time, String location, String category) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.time = time;
        this.location = location;
        this.category = category;
    }

    public ReminderModel(String title, String description, String time, String location, String category) {
        this.title = title;
        this.description = description;
        this.time = time;
        this.location = location;
        this.category = category;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getTime() { return time; }
    public String getLocation() { return location; }
    public String getCategory() { return category; }
}
