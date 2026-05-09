package com.example.shesecure.activitypages;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.shesecure.R;
import com.example.shesecure.adapters.VideosAdapter;
import com.example.shesecure.model.Video;
import java.util.ArrayList;
import java.util.List;

public class SafetyVideosActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_safety_videos);

        RecyclerView videosRecyclerView = findViewById(R.id.videos_recycler_view);
        TextView noVideosTextView = findViewById(R.id.text_no_videos);
        videosRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<Video> videos = new ArrayList<>();
        // Add some sample videos
        videos.add(new Video("Self Defense Moves Every Woman Should Know", "https://www.youtube.com/watch?v=c_S_b_n53-w"));
        videos.add(new Video("Top 5 Self-Defense Moves for Women", "https://www.youtube.com/watch?v=KVpxP3qA2EE"));

        if (videos.isEmpty()) {
            videosRecyclerView.setVisibility(View.GONE);
            noVideosTextView.setVisibility(View.VISIBLE);
        } else {
            videosRecyclerView.setVisibility(View.VISIBLE);
            noVideosTextView.setVisibility(View.GONE);
            VideosAdapter adapter = new VideosAdapter(videos, this);
            videosRecyclerView.setAdapter(adapter);
        }
    }
}
