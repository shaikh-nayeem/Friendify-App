package com.example.project_2application;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class Profile2Activity extends AppCompatActivity {

    private ImageButton btnDislike, btnStar;
    private ImageView btnLike;
    private ImageView navHome, navExplore, navChat, navNotification, navProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_2);

        // Initialize Main Action Buttons
        btnDislike = findViewById(R.id.btnDislike);
        btnStar = findViewById(R.id.btnStar);
        btnLike = findViewById(R.id.btnLike);

        // Initialize Bottom Navigation Icons
        navHome = findViewById(R.id.navHome);
        navExplore = findViewById(R.id.navExplore);
        navChat = findViewById(R.id.navChat);
        navNotification = findViewById(R.id.navNotification);
        navProfile = findViewById(R.id.navProfile);

        // Action Button Listeners
        btnDislike.setOnClickListener(v -> Toast.makeText(this, "Passed on Alisha", Toast.LENGTH_SHORT).show());
        
        btnStar.setOnClickListener(v -> Toast.makeText(this, "Super Liked Alisha!", Toast.LENGTH_SHORT).show());
        
        btnLike.setOnClickListener(v -> {
            Toast.makeText(this, "Liked Alisha!", Toast.LENGTH_SHORT).show();
            // Navigate to FriendsRequestActivity
            Intent intent = new Intent(Profile2Activity.this, FriendsRequestActivity.class);
            startActivity(intent);
        });

        // Bottom Navigation Listeners
        navHome.setOnClickListener(v -> {
            // Already on home/discovery
        });

        navExplore.setOnClickListener(v -> {
            Intent intent = new Intent(this, FilterActivity.class);
            startActivity(intent);
        });

        navChat.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChatActivity.class);
            startActivity(intent);
        });

        navNotification.setOnClickListener(v -> {
            Toast.makeText(this, "No new notifications", Toast.LENGTH_SHORT).show();
        });

        navProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
        });
        
        if (findViewById(R.id.btnMenu) != null) {
            findViewById(R.id.btnMenu).setOnClickListener(v -> {
                Toast.makeText(this, "Menu Clicked", Toast.LENGTH_SHORT).show();
            });
        }
    }
}
