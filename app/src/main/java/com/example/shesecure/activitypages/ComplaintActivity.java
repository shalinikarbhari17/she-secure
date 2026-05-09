package com.example.shesecure.activitypages;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.shesecure.R;
import com.example.shesecure.models.Complaint;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;

public class ComplaintActivity extends AppCompatActivity {

    private Button submitComplaintButton;
    private EditText complaintTitleEditText;
    private EditText complaintEditText;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Submit Complaint");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        complaintTitleEditText = findViewById(R.id.complaint_title_edit_text);
        complaintEditText = findViewById(R.id.complaint_edit_text);
        submitComplaintButton = findViewById(R.id.submit_complaint_button);
        progressBar = findViewById(R.id.progress_bar_complaint);

        submitComplaintButton.setOnClickListener(v -> {
            String title = complaintTitleEditText.getText().toString().trim();
            String description = complaintEditText.getText().toString().trim();

            if (validateFields(title, description)) {
                saveComplaint(title, description);
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private boolean validateFields(String title, String description) {
        if (TextUtils.isEmpty(title)) {
            complaintTitleEditText.setError("Title is required");
            return false;
        }
        if (TextUtils.isEmpty(description)) {
            complaintEditText.setError("Description is required");
            return false;
        }
        return true;
    }

    private void saveComplaint(String title, String description) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You need to be logged in to submit a complaint.", Toast.LENGTH_SHORT).show();
            return;
        }
        
        submitComplaintButton.setEnabled(false);
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        String userId = currentUser.getUid();
        String userName = currentUser.getDisplayName();
        if (userName == null || userName.isEmpty()) {
            userName = currentUser.getEmail();
        }
        if (userName == null || userName.isEmpty()) {
            userName = "Anonymous";
        }
        
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String complaintId = db.collection("complaints").document().getId();
        
        Complaint complaint = new Complaint(title, description, "Pending", userId, userName, "Unknown");
        complaint.setId(complaintId);
        complaint.setDateTime(new Date());

        db.collection("complaints").document(complaintId)
                .set(complaint)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Your complaint has been submitted successfully.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error submitting complaint: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    submitComplaintButton.setEnabled(true);
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                });
    }
}
