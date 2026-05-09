package com.example.shesecure.model;

public class Video {
    private String title;
    private String url;

    public Video(String title, String url) {
        this.title = title;
        this.url = url;
    }

    public String getTitle() {
        return title;
    }

    public String getUrl() {
        return url;
    }

    public String getVideoId() {
        String videoId = "";
        if (url != null && url.contains("v=")) {
            videoId = url.substring(url.indexOf("v=") + 2);
            int ampersandPosition = videoId.indexOf('&');
            if (ampersandPosition != -1) {
                videoId = videoId.substring(0, ampersandPosition);
            }
        }
        return videoId;
    }
}
