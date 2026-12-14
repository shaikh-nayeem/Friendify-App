package com.example.project_2application;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class FriendsRequestActivity extends AppCompatActivity {

    Button accept1, reject1, accept2, reject2;
    ImageView img1, img2;
    TextView name1, name2;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_friends_request);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        img1 = findViewById(R.id.img1);
        name1 = findViewById(R.id.name1);
        accept1 = findViewById(R.id.accept1);
        reject1 = findViewById(R.id.reject1);

        img2 = findViewById(R.id.img2);
        name2 = findViewById(R.id.name2);
        accept2 = findViewById(R.id.accept2);
        reject2 = findViewById(R.id.reject2);

        // First User Logic
        accept1.setOnClickListener(v -> {
            logAction("accept", "John");
            Toast.makeText(this, "John Accepted", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, FriendsSuccessActivity.class);
            intent.putExtra("USER_IMAGE", R.drawable.john);
            startActivity(intent);
        });

        reject1.setOnClickListener(v -> {
            logAction("reject", "John");
            Toast.makeText(this, "John Rejected", Toast.LENGTH_SHORT).show();
            img1.setVisibility(View.GONE);
            name1.setVisibility(View.GONE);
            accept1.setVisibility(View.GONE);
            reject1.setVisibility(View.GONE);
        });

        // Second User Logic
        accept2.setOnClickListener(v -> {
            logAction("accept", "Alisha");
            Toast.makeText(this, "Alisha Accepted", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, FriendsSuccessActivity.class);
            intent.putExtra("USER_IMAGE", R.drawable.alisha);
            startActivity(intent);
        });

        reject2.setOnClickListener(v -> {
            logAction("reject", "Alisha");
            Toast.makeText(this, "Alisha Rejected", Toast.LENGTH_SHORT).show();
            img2.setVisibility(View.GONE);
            name2.setVisibility(View.GONE);
            accept2.setVisibility(View.GONE);
            reject2.setVisibility(View.GONE);
        });
    }

    private void logAction(String action, String targetName) {
        if (mAuth.getCurrentUser() == null) return;

        Map<String, Object> log = new HashMap<>();
        log.put("userId", mAuth.getCurrentUser().getUid());
        log.put("action", action);
        log.put("target", targetName);
        log.put("timestamp", com.google.firebase.Timestamp.now());

        db.collection("friend_actions").add(log);
    }
}

