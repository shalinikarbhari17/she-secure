package com.example.shesecure.activitypages;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.shesecure.R;
import com.example.shesecure.adapters.ComplaintAdapter;
import com.example.shesecure.models.Complaint;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminComplaintsActivity extends AppCompatActivity {

    private RecyclerView complaintsRecyclerView;
    private ComplaintAdapter complaintAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_complaints);

        complaintsRecyclerView = findViewById(R.id.complaints_recycler_view);
        complaintsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadComplaints();
    }

    private void loadComplaints() {
        FirebaseFirestore.getInstance().collection("complaints")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Complaint> complaints = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            complaints.add(document.toObject(Complaint.class));
                        }
                        complaintAdapter = new ComplaintAdapter(complaints);
                        complaintsRecyclerView.setAdapter(complaintAdapter);
                    } else {
                        Toast.makeText(this, "Failed to load complaints", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
