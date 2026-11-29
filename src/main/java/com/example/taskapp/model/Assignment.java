package com.example.taskapp.model;

import java.time.LocalDateTime;

public class Assignment {
    private int id;
    private String courseName;
    private String title;
    private String description;
    private LocalDateTime deadline;
    private boolean submitted;

    public Assignment(int id, String courseName, String title,
                      String description, LocalDateTime deadline, boolean submitted) {
        this.id = id;
        this.courseName = courseName;
        this.title = title;
        this.description = description;
        this.deadline = deadline;
        this.submitted = submitted;
    }

    public int getId() { return id; }
    public String getCourseName() { return courseName; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDateTime getDeadline() { return deadline; }
    public boolean isSubmitted() { return submitted; }
    public void setSubmitted(boolean submitted) { this.submitted = submitted; }
}
