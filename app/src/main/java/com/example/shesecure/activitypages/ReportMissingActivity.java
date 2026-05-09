package com.example.shesecure.activitypages;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.shesecure.R;

public class ReportMissingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_missing);

        EditText childNameEditText = findViewById(R.id.child_name_edit_text);
        Button submitReportButton = findViewById(R.id.submit_report_button);

        submitReportButton.setOnClickListener(v -> {
            String childName = childNameEditText.getText().toString();
            if (!childName.isEmpty()) {
                // For now, just show a toast message
                Toast.makeText(this, "Report for " + childName + " submitted", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Please enter the child\'s name", Toast.LENGTH_SHORT).show();
            }
        });
    }
}