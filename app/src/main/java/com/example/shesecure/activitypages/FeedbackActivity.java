package com.example.shesecure.activitypages;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.shesecure.R;

public class FeedbackActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        EditText feedbackEditText = findViewById(R.id.feedback_edit_text);
        Button submitFeedbackButton = findViewById(R.id.submit_feedback_button);

        submitFeedbackButton.setOnClickListener(v -> {
            String feedback = feedbackEditText.getText().toString();
            if (feedback.isEmpty()) {
                Toast.makeText(this, "Please enter your feedback", Toast.LENGTH_SHORT).show();
            } else {
                // Here you can handle the feedback submission, e.g., send it to a server
                Toast.makeText(this, "Feedback submitted", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
