package com.example.project_2application;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class EmailVerificationActivity extends AppCompatActivity {

    private final String CORRECT_CODE = "1234";
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_email_verification);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        EditText etCode = findViewById(R.id.etCode);
        ImageButton btnSubmitArrow = findViewById(R.id.btnSubmitArrow);

        // Logic for Send Verification Code button
        findViewById(R.id.btnVerify).setOnClickListener(v -> {
            Toast.makeText(this, "Verification code sent to your email", Toast.LENGTH_SHORT).show();
            etCode.setText(""); // Clear field for user input
        });

        // Logic for the arrow button next to the input box
        btnSubmitArrow.setOnClickListener(v -> {
            String inputCode = etCode.getText().toString().trim();
            if (inputCode.equals(CORRECT_CODE)) {
                markEmailAsVerified();
            } else {
                Toast.makeText(this, "Invalid Code. Please enter 1234", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void markEmailAsVerified() {
        if (mAuth.getCurrentUser() == null) return;
        
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
                .update("isEmailVerifiedByCode", true)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Email Verified Successfully", Toast.LENGTH_SHORT).show();
                    // Navigate back to VerificationActivity
                    Intent intent = new Intent(EmailVerificationActivity.this, VerificationActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
