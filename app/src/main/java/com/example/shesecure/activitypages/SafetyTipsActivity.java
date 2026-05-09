package com.example.shesecure.activitypages;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.example.shesecure.R;

public class SafetyTipsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_safety_tips);

        Button safetyVideosButton = findViewById(R.id.safety_videos_button);
        safetyVideosButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SafetyTipsActivity.this, SafetyVideosActivity.class);
                startActivity(intent);
            }
        });

        Button selfDefenceVideosButton = findViewById(R.id.self_defence_videos_button);
        selfDefenceVideosButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(SafetyTipsActivity.this, "TODO: Implement Self Defence Videos", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
