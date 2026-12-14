package com.example.project_2application;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class JoinGroupsActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_groups);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Back button to return to AccountActivity
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            Intent intent = new Intent(JoinGroupsActivity.this, AccountActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        // Join buttons logic
        setupJoinButton(R.id.btnJoin1, "Designers Group");
        setupJoinButton(R.id.btnJoin2, "Developers Group");
        setupJoinButton(R.id.btnJoin3, "Photography Group");
        setupJoinButton(R.id.btnJoin4, "Travelers Group");
        setupJoinButton(R.id.btnJoin5, "Gamers Group");
    }

    private void setupJoinButton(int resId, String groupName) {
        MaterialButton btn = findViewById(resId);
        if (btn != null) {
            btn.setOnClickListener(v -> {
                if (mAuth.getCurrentUser() == null) return;

                Map<String, Object> joinData = new HashMap<>();
                joinData.put("userId", mAuth.getCurrentUser().getUid());
                joinData.put("groupName", groupName);
                joinData.put("timestamp", com.google.firebase.Timestamp.now());

                db.collection("group_joins").add(joinData)
                    .addOnSuccessListener(documentReference -> {
                        btn.setText("Joined");
                        btn.setEnabled(false);
                        Toast.makeText(this, "Joined " + groupName + " successfully!", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            });
        }
    }
}

