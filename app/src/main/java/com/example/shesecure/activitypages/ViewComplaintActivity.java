package com.example.shesecure.activitypages;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.shesecure.R;
import com.example.shesecure.adapters.ComplaintAdapter;
import com.example.shesecure.database.AppDatabase;
import com.example.shesecure.models.Complaint;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ViewComplaintActivity extends AppCompatActivity {

    private RecyclerView complaintsRecyclerView;
    private ComplaintAdapter complaintAdapter;
    private AppDatabase db;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_complaint);

        db = Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "database-name").build();

        complaintsRecyclerView = findViewById(R.id.complaints_recycler_view);
        complaintsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        executorService.execute(() -> {
            List<Complaint> complaints = db.complaintDao().getAllComplaints();
            runOnUiThread(() -> {
                complaintAdapter = new ComplaintAdapter(complaints);
                complaintsRecyclerView.setAdapter(complaintAdapter);
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
