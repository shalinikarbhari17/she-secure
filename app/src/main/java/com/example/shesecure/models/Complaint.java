package com.example.shesecure.models;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

@Entity(tableName = "Complaint")
public class Complaint {
    @PrimaryKey
    @NonNull
    @DocumentId
    private String id = "";
    private String title;
    private String description;
    @ServerTimestamp
    private Date dateTime;
    private String status;
    private String userId;
    private String userName;
    private String location;
    private String adminMessage;

    public Complaint() {
        // Default constructor required for calls to DataSnapshot.getValue(Complaint.class)
    }

    @Ignore
    public Complaint(String title, String description, String status) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.adminMessage = "";
    }

    @Ignore
    public Complaint(String title, String description, String status, String userId, String userName, String location) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.userId = userId;
        this.userName = userName;
        this.location = location;
        this.adminMessage = "";
    }

    @NonNull
    public String getId() {
        return id;
    }

    public void setId(@NonNull String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getDateTime() {
        return dateTime;
    }

    public void setDateTime(Date dateTime) {
        this.dateTime = dateTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getAdminMessage() {
        return adminMessage;
    }

    public void setAdminMessage(String adminMessage) {
        this.adminMessage = adminMessage;
    }
}
