package com.example.shesecure.activitypages;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import com.example.shesecure.R;
import com.example.shesecure.adapters.WizardPagerAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class WizardActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private ImageView dot1;
    private ImageView dot2;
    private ImageView dot3;
    private FirebaseAuth mAuth;

    private ViewPager2.OnPageChangeCallback pageChangeCallback = new ViewPager2.OnPageChangeCallback() {
        @Override
        public void onPageSelected(int position) {
            updateDots(position);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wizard);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if(currentUser != null){
            Intent intent = new Intent(WizardActivity.this, MainpageActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        viewPager = findViewById(R.id.viewPager);
        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);

        WizardPagerAdapter adapter = new WizardPagerAdapter(this);
        viewPager.setAdapter(adapter);
        viewPager.registerOnPageChangeCallback(pageChangeCallback);

    }

    private void updateDots(int position) {
        dot1.setImageResource(position == 0 ? R.drawable.ic_dot_selected : R.drawable.ic_dot_unselected);
        dot2.setImageResource(position == 1 ? R.drawable.ic_dot_selected : R.drawable.ic_dot_unselected);
        dot3.setImageResource(position == 2 ? R.drawable.ic_dot_selected : R.drawable.ic_dot_unselected);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (viewPager != null) {
            viewPager.unregisterOnPageChangeCallback(pageChangeCallback);
        }
    }
}
