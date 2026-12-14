package com.example.project_2application;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    ImageButton like, dislike, star;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        like = findViewById(R.id.btnLike);
        dislike = findViewById(R.id.btnDislike);
        star = findViewById(R.id.btnStar);

        // Like button logic: navigate to FriendsRequestActivity
        like.setOnClickListener(v -> {
            Toast.makeText(this, "Liked!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, FriendsRequestActivity.class);
            startActivity(intent);
        });

        // Dislike button logic: navigate to Profile2Activity
        dislike.setOnClickListener(v -> {
            Toast.makeText(this, "Disliked!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, Profile2Activity.class);
            startActivity(intent);
        });

        star.setOnClickListener(v ->
                Toast.makeText(this, "Super Star!", Toast.LENGTH_SHORT).show());
    }
}
