package com.example.shesecure.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.shesecure.models.Complaint;

import java.util.List;

@Dao
public interface ComplaintDao {

    @Insert
    void insert(Complaint complaint);

    @Query("SELECT * FROM Complaint")
    List<Complaint> getAllComplaints();
}
