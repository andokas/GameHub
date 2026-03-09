package com.example.gestorvideojuegos.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "games")
public class Game {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;
    private String genre;
    private String platform;
    private String developer;
    private int releaseYear;
    private float rating;       // 0-10
    private String status;      // "COLLECTION" or "BACKLOG"
    private String notes;
    private boolean completed;
    private long addedDate;

    public Game() {}

    public Game(String title, String genre, String platform, String developer,
                int releaseYear, float rating, String status, String notes, boolean completed) {
        this.title = title;
        this.genre = genre;
        this.platform = platform;
        this.developer = developer;
        this.releaseYear = releaseYear;
        this.rating = rating;
        this.status = status;
        this.notes = notes;
        this.completed = completed;
        this.addedDate = System.currentTimeMillis();
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public String getDeveloper() { return developer; }
    public void setDeveloper(String developer) { this.developer = developer; }

    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) { this.releaseYear = releaseYear; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public long getAddedDate() { return addedDate; }
    public void setAddedDate(long addedDate) { this.addedDate = addedDate; }

    public static final String STATUS_COLLECTION = "COLLECTION";
    public static final String STATUS_BACKLOG = "BACKLOG";
}
