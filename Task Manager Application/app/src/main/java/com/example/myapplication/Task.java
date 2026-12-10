package com.example.myapplication;

import java.io.Serializable;

import java.text.SimpleDateFormat;                // Converts text to dates and dates to text
import java.util.Date;                            // Holds a date/time value
import java.util.Locale;                          // English month names and AM/PM                          // English month names and AM/PM

// Represents one task. Serializable lets us send it between screens using Intent.
public class Task implements Serializable {

    // Task data
    private int id;               // Unique number for each task
    private String title;         // e.g. "Review Android Lecture"
    private String description;   // Task details
    private String date;          // e.g. "Dec 8, 2026"
    private String time;          // e.g. "4:30 PM"
    private String category;      // e.g. "Study", "Programming", "Project"
    private String priority;      // "Normal", "Important" or "Urgent"
    private boolean reminder;     // Reminder ON or OFF
    private boolean completed;    // Task done or not

    // Constructor: creates a new task with all its data
    public Task(int id, String title, String description, String date, String time,
                String category, String priority, boolean reminder) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.time = time;
        this.category = category;
        this.priority = priority;
        this.reminder = reminder;
        this.completed = false;   // New tasks start as not completed
    }

    // Getters: read the data
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getCategory() { return category; }
    public String getPriority() { return priority; }
    public boolean isReminder() { return reminder; }
    public boolean isCompleted() { return completed; }

    // Date for display: "2026-12-08" becomes "Dec 8, 2026"
    public String getDisplayDate() {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date);      // Read the database format
            return new SimpleDateFormat("MMM d, yyyy", Locale.US).format(d);         // Write the display format
        } catch (Exception e) {
            return date;                          // Not in yyyy-MM-dd format: show it as it is
        }
    }

    // Time for display: "16:30" becomes "4:30 PM"
    public String getDisplayTime() {
        try {
            Date t = new SimpleDateFormat("HH:mm", Locale.US).parse(time);           // Read the 24-hour format
            return new SimpleDateFormat("h:mm a", Locale.US).format(t);              // Write the 12-hour format
        } catch (Exception e) {
            return time;                          // Not in HH:mm format: show it as it is
        }
    }

    // Setters: change the data that our screen can change
    public void setReminder(boolean reminder) { this.reminder = reminder; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}