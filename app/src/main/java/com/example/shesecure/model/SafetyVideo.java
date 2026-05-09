package com.example.shesecure.model;

public class SafetyVideo {
    private String title;
    private String videoId;

    public SafetyVideo(String title, String videoId) {
        this.title = title;
        this.videoId = videoId;
    }

    public String getTitle() {
        return title;
    }

    public String getVideoId() {
        return videoId;
    }
}
