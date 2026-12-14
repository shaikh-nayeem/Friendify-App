package com.example.project_2application;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class FriendsSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_friends_success);

        ImageView profileImage = findViewById(R.id.profileImage);

        // Get the image resource ID passed from FriendsRequestActivity
        int imageResId = getIntent().getIntExtra("USER_IMAGE", R.drawable.alisha);
        
        // Set the image to the ImageView
        profileImage.setImageResource(imageResId);

        // Wait for 10 seconds then redirect to ChatListActivity
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(FriendsSuccessActivity.this, ChatListActivity.class);
            startActivity(intent);
            finish();
        }, 10000); // 10000 milliseconds = 10 seconds
    }
}
