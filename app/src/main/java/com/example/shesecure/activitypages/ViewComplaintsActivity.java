package com.example.shesecure.activitypages;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class ViewComplaintsActivity extends AppCompatActivity {

    private static final String TAG = "ViewComplaintsActivity";
    private RecyclerView complaintsRecyclerView;
    private FirestoreRecyclerAdapter<Complaint, ComplaintViewHolder> adapter;
    private ProgressBar progressBar;
    private View noComplaintsLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_view_complaints);

            complaintsRecyclerView = findViewById(R.id.complaints_recycler_view);
            if (complaintsRecyclerView != null) {
                complaintsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            }
            
            progressBar = findViewById(R.id.progress_bar);
            noComplaintsLayout = findViewById(R.id.no_complaints_layout);

            loadComplaints();
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: ", e);
            Toast.makeText(this, "Something went wrong while loading the page.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadComplaints() {
        try {
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            if (currentUser == null) {
                Toast.makeText(this, "You must be logged in to view complaints.", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            if (progressBar != null) {
                progressBar.setVisibility(View.VISIBLE);
            }

            String userId = currentUser.getUid();
            // Note: If this query fails, it might be due to missing Firestore index.
            // Check Logcat for a link to create the index.
            Query query = FirebaseFirestore.getInstance()
                    .collection("complaints")
                    .whereEqualTo("userId", userId)
                    .orderBy("dateTime", Query.Direction.DESCENDING);

            FirestoreRecyclerOptions<Complaint> options = new FirestoreRecyclerOptions.Builder<Complaint>()
                    .setQuery(query, Complaint.class)
                    .build();

            adapter = new FirestoreRecyclerAdapter<Complaint, ComplaintViewHolder>(options) {
                @Override
                public void onDataChanged() {
                    if (progressBar != null) {
                        progressBar.setVisibility(View.GONE);
                    }
                    if (getItemCount() == 0) {
                        if (noComplaintsLayout != null) {
                            noComplaintsLayout.setVisibility(View.VISIBLE);
                        }
                    } else {
                        if (noComplaintsLayout != null) {
                            noComplaintsLayout.setVisibility(View.GONE);
                        }
                    }
                }

                @Override
                public void onError(@NonNull FirebaseFirestoreException e) {
                    Log.e(TAG, "Firestore error: ", e);
                    if (progressBar != null) {
                        progressBar.setVisibility(View.GONE);
                    }
                    // Handle index missing error specifically if possible, or generic message
                    Toast.makeText(ViewComplaintsActivity.this, "Error fetching complaints. Please try again later.", Toast.LENGTH_SHORT).show();
                }

                @Override
                protected void onBindViewHolder(@NonNull ComplaintViewHolder holder, int position, @NonNull Complaint model) {
                    try {
                        if (model != null) {
                            holder.bind(model);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error binding view holder: ", e);
                    }
                }

                @NonNull
                @Override
                public ComplaintViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                    View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_complaint, parent, false);
                    return new ComplaintViewHolder(view);
                }
            };

            if (complaintsRecyclerView != null) {
                complaintsRecyclerView.setAdapter(adapter);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in loadComplaints: ", e);
            if (progressBar != null) {
                progressBar.setVisibility(View.GONE);
            }
            Toast.makeText(this, "Failed to load complaints.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        try {
            if (adapter != null) {
                adapter.startListening();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in onStart: ", e);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        try {
            if (adapter != null) {
                adapter.stopListening();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in onStop: ", e);
        }
    }

    public static class ComplaintViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleTextView;
        private final TextView descriptionTextView;
        private final TextView dateTextView;
        private final TextView timeTextView;
        private final TextView statusTextView;
        private final TextView adminMessageTextView;

        public ComplaintViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.complaint_title_text_view);
            descriptionTextView = itemView.findViewById(R.id.complaint_description_text_view);
            dateTextView = itemView.findViewById(R.id.tv_complaint_date);
            timeTextView = itemView.findViewById(R.id.tv_complaint_time);
            statusTextView = itemView.findViewById(R.id.tvComplaintStatus);
            adminMessageTextView = itemView.findViewById(R.id.tvAdminMessage);
        }

        public void bind(Complaint complaint) {
            if (complaint == null) return;

            if (titleTextView != null) {
                titleTextView.setText(complaint.getTitle() != null ? complaint.getTitle() : "No Title");
            }
            if (descriptionTextView != null) {
                descriptionTextView.setText(complaint.getDescription() != null ? complaint.getDescription() : "");
            }
            if (statusTextView != null) {
                String status = complaint.getStatus() != null ? complaint.getStatus() : "Pending";
                statusTextView.setText(status);
                
                // Color coding for status
                int color;
                switch (status.toLowerCase()) {
                    case "resolved":
                        color = 0xFF2E7D32; // Green
                        break;
                    case "rejected":
                        color = 0xFFC62828; // Red
                        break;
                    case "in process":
                        color = 0xFF1976D2; // Blue
                        break;
                    default:
                        color = 0xFF9D4EDD; // Purple (Theme color)
                        break;
                }
                statusTextView.setTextColor(color);
            }

            if (complaint.getDateTime() != null) {
                try {
                    SimpleDateFormat dateSdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    SimpleDateFormat timeSdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
                    
                    if (dateTextView != null) dateTextView.setText(dateSdf.format(complaint.getDateTime()));
                    if (timeTextView != null) timeTextView.setText(timeSdf.format(complaint.getDateTime()));
                } catch (Exception e) {
                    if (dateTextView != null) dateTextView.setText("N/A");
                    if (timeTextView != null) timeTextView.setText("N/A");
                }
            } else {
                if (dateTextView != null) dateTextView.setText("N/A");
                if (timeTextView != null) timeTextView.setText("N/A");
            }

            if (adminMessageTextView != null) {
                if (complaint.getAdminMessage() != null && !complaint.getAdminMessage().isEmpty()) {
                    adminMessageTextView.setText("Admin Note: " + complaint.getAdminMessage());
                    adminMessageTextView.setVisibility(View.VISIBLE);
                } else {
                    adminMessageTextView.setVisibility(View.GONE);
                }
            }
        }
    }
}
