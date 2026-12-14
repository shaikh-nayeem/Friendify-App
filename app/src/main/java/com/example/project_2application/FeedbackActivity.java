package com.example.project_2application;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class FeedbackActivity extends AppCompatActivity {

    private TextView[] emojis = new TextView[5];
    private String selectedEmoji = "😍"; // Default
    private RadioGroup rgIssues;
    private EditText etComment;
    private Button btnSubmit;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Initialize Emojis
        emojis[0] = findViewById(R.id.emoji1);
        emojis[1] = findViewById(R.id.emoji2);
        emojis[2] = findViewById(R.id.emoji3);
        emojis[3] = findViewById(R.id.emoji4);
        emojis[4] = findViewById(R.id.emoji5);

        for (TextView emoji : emojis) {
            emoji.setOnClickListener(v -> {
                resetEmojiBackgrounds();
                v.setBackgroundResource(R.drawable.emoji_selected);
                selectedEmoji = ((TextView) v).getText().toString();
            });
        }

        rgIssues = findViewById(R.id.rgIssues);
        etComment = findViewById(R.id.etComment);
        btnSubmit = findViewById(R.id.btnSubmit);

        // Back button logic to return to AccountActivity
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            Intent intent = new Intent(FeedbackActivity.this, AccountActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        btnSubmit.setOnClickListener(v -> {
            int selectedId = rgIssues.getCheckedRadioButtonId();
            RadioButton rb = findViewById(selectedId);
            String issue = (rb != null) ? rb.getText().toString() : "None";
            String comment = etComment.getText().toString();

            if (mAuth.getCurrentUser() == null) return;

            Map<String, Object> feedback = new HashMap<>();
            feedback.put("userId", mAuth.getCurrentUser().getUid());
            feedback.put("emoji", selectedEmoji);
            feedback.put("issue", issue);
            feedback.put("comment", comment);
            feedback.put("timestamp", com.google.firebase.Timestamp.now());

            db.collection("feedback").add(feedback)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Feedback Sent Successfully!", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(FeedbackActivity.this, AccountActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }

    private void resetEmojiBackgrounds() {
        for (TextView emoji : emojis) {
            emoji.setBackgroundResource(R.drawable.bg_input);
        }
    }
}
