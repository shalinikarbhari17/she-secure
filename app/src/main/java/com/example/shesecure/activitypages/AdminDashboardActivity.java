package com.example.shesecure.activitypages;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.shesecure.R;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvTotal, tvPending, tvInProcess, tvResolved, tvRejected;
    private Button btnManage, btnLogout;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        tvTotal = findViewById(R.id.tvTotalComplaints);
        tvPending = findViewById(R.id.tvPendingComplaints);
        tvInProcess = findViewById(R.id.tvInProcessComplaints);
        tvResolved = findViewById(R.id.tvResolvedComplaints);
        tvRejected = findViewById(R.id.tvRejectedComplaints);
        btnManage = findViewById(R.id.btnManageComplaints);
        btnLogout = findViewById(R.id.btnAdminLogout);

        db = FirebaseFirestore.getInstance();

        loadStats();

        btnManage.setOnClickListener(v -> startActivity(new Intent(this, AdminManageComplaintsActivity.class)));
        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminLoginActivity.class));
            finish();
        });
    }

    private void loadStats() {
        db.collection("complaints").addSnapshotListener((value, error) -> {
            if (error != null || value == null) return;

            int total = value.size();
            int pending = 0;
            int inProcess = 0;
            int resolved = 0;
            int rejected = 0;

            for (com.google.firebase.firestore.DocumentSnapshot doc : value) {
                String status = doc.getString("status");
                if ("Pending".equalsIgnoreCase(status)) pending++;
                else if ("In Process".equalsIgnoreCase(status)) inProcess++;
                else if ("Resolved".equalsIgnoreCase(status)) resolved++;
                else if ("Rejected".equalsIgnoreCase(status)) rejected++;
            }

            tvTotal.setText(String.valueOf(total));
            tvPending.setText(String.valueOf(pending));
            tvInProcess.setText(String.valueOf(inProcess));
            tvResolved.setText(String.valueOf(resolved));
            tvRejected.setText(String.valueOf(rejected));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }
}
