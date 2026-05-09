package com.example.shesecure.activitypages;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.shesecure.R;
import com.example.shesecure.models.Complaint;
import com.firebase.ui.firestore.FirestoreRecyclerAdapter;
import com.firebase.ui.firestore.FirestoreRecyclerOptions;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class AdminManageComplaintsActivity extends AppCompatActivity {

    private static final String TAG = "AdminManageComplaints";
    private RecyclerView recyclerView;
    private FirestoreRecyclerAdapter<Complaint, AdminComplaintViewHolder> adapter;
    private FirebaseFirestore db;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_manage_complaints);

        recyclerView = findViewById(R.id.rvAdminComplaints);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        // We'll assume the ProgressBar is in the layout, or we'll just handle visibility if it exists
        progressBar = findViewById(R.id.progressBarAdmin); 
        
        db = FirebaseFirestore.getInstance();

        setupAdapter();
    }

    private void setupAdapter() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        Query query = db.collection("complaints").orderBy("dateTime", Query.Direction.DESCENDING);

        FirestoreRecyclerOptions<Complaint> options = new FirestoreRecyclerOptions.Builder<Complaint>()
                .setQuery(query, Complaint.class)
                .build();

        adapter = new FirestoreRecyclerAdapter<Complaint, AdminComplaintViewHolder>(options) {
            @Override
            protected void onBindViewHolder(@NonNull AdminComplaintViewHolder holder, int position, @NonNull Complaint model) {
                holder.bind(model, db);
            }

            @NonNull
            @Override
            public AdminComplaintViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_complaint, parent, false);
                return new AdminComplaintViewHolder(view);
            }

            @Override
            public void onDataChanged() {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                if (getItemCount() == 0) {
                    Toast.makeText(AdminManageComplaintsActivity.this, "No complaints found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(@NonNull FirebaseFirestoreException e) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                Log.e(TAG, "Error loading complaints", e);
                Toast.makeText(AdminManageComplaintsActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };

        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (adapter != null) adapter.startListening();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (adapter != null) adapter.stopListening();
    }

    public static class AdminComplaintViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTitle, tvUser, tvLocation, tvDate, tvDesc, tvComplaintId;
        private final Spinner spinnerStatus;
        private final EditText etNote;
        private final Button btnUpdate;

        public AdminComplaintViewHolder(@NonNull View itemView) {
            super(itemView);
            tvComplaintId = itemView.findViewById(R.id.tvAdminComplaintId); // We'll add this ID to layout or just ignore if not present
            tvTitle = itemView.findViewById(R.id.tvAdminComplaintTitle);
            tvUser = itemView.findViewById(R.id.tvAdminUserName);
            tvLocation = itemView.findViewById(R.id.tvAdminLocation);
            tvDate = itemView.findViewById(R.id.tvAdminDate);
            tvDesc = itemView.findViewById(R.id.tvAdminDescription);
            spinnerStatus = itemView.findViewById(R.id.spinnerAdminStatus);
            etNote = itemView.findViewById(R.id.etAdminNote);
            btnUpdate = itemView.findViewById(R.id.btnUpdateAdminComplaint);
        }

        public void bind(Complaint complaint, FirebaseFirestore db) {
            if (complaint == null) return;

            if (tvComplaintId != null) tvComplaintId.setText("ID: " + complaint.getId());
            tvTitle.setText(complaint.getTitle() != null ? complaint.getTitle() : "No Title");
            tvUser.setText("User: " + (complaint.getUserName() != null ? complaint.getUserName() : "Unknown") 
                    + " (" + (complaint.getUserId() != null ? complaint.getUserId() : "N/A") + ")");
            tvLocation.setText("Location: " + (complaint.getLocation() != null ? complaint.getLocation() : "Unknown"));
            
            // Fix: Ensure full description is displayed
            tvDesc.setText(complaint.getDescription() != null ? complaint.getDescription() : "No description provided.");

            if (complaint.getDateTime() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                tvDate.setText("Date: " + sdf.format(complaint.getDateTime()));
            } else {
                tvDate.setText("Date: N/A");
            }

            // Set spinner selection based on status
            String status = complaint.getStatus();
            if ("Pending".equalsIgnoreCase(status)) spinnerStatus.setSelection(0);
            else if ("In Process".equalsIgnoreCase(status)) spinnerStatus.setSelection(1);
            else if ("Resolved".equalsIgnoreCase(status)) spinnerStatus.setSelection(2);
            else if ("Rejected".equalsIgnoreCase(status)) spinnerStatus.setSelection(3);

            if (etNote != null) etNote.setText(complaint.getAdminMessage());

            btnUpdate.setOnClickListener(v -> {
                String newStatus = spinnerStatus.getSelectedItem().toString();
                String newNote = etNote != null ? etNote.getText().toString().trim() : "";

                if (complaint.getId() == null || complaint.getId().isEmpty()) {
                    Toast.makeText(itemView.getContext(), "Error: Complaint ID is missing", Toast.LENGTH_SHORT).show();
                    return;
                }

                btnUpdate.setEnabled(false);
                db.collection("complaints").document(complaint.getId())
                        .update("status", newStatus, "adminMessage", newNote)
                        .addOnSuccessListener(aVoid -> {
                            btnUpdate.setEnabled(true);
                            Toast.makeText(itemView.getContext(), "Complaint updated successfully", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            btnUpdate.setEnabled(true);
                            Toast.makeText(itemView.getContext(), "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            });
        }
    }
}
