package com.example.project_2application;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class VerificationActivity extends AppCompatActivity {

    private TextView btnEmail, btnSelfie;
    private Button btnNext;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private boolean isEmailVerified = false;
    private boolean isSelfieVerified = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verification);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        btnEmail = findViewById(R.id.btnEmail);
        btnSelfie = findViewById(R.id.btnSelfie);
        btnNext = findViewById(R.id.btnNext);

        btnEmail.setOnClickListener(v -> {
            Intent intent = new Intent(VerificationActivity.this, EmailVerificationActivity.class);
            startActivity(intent);
        });

        btnSelfie.setOnClickListener(v -> {
            Intent intent = new Intent(VerificationActivity.this, SelfieVerificationActivity.class);
            startActivity(intent);
        });

        btnNext.setOnClickListener(v -> {
            if (isEmailVerified && isSelfieVerified) {
                Intent intent = new Intent(VerificationActivity.this, SuccessActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Please complete both verifications first!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkVerificationStatus();
    }

    private void checkVerificationStatus() {
        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();

        db.collection("users").document(userId).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                // Check code verification
                Boolean emailCodeDone = documentSnapshot.getBoolean("isEmailVerifiedByCode");
                isEmailVerified = (emailCodeDone != null && emailCodeDone);
                updateButtonUI(btnEmail, isEmailVerified, "Email Verified ✓");

                // Check selfie verification
                Boolean selfieDone = documentSnapshot.getBoolean("isVerified");
                isSelfieVerified = (selfieDone != null && selfieDone);
                updateButtonUI(btnSelfie, isSelfieVerified, "Selfie Verified ✓");
            }
        });
    }

    private void updateButtonUI(TextView button, boolean isDone, String successText) {
        if (isDone) {
            button.setBackgroundResource(R.drawable.circle_green);
            button.setText(successText);
            button.setTextColor(Color.WHITE);
            button.setClickable(false);
        }
    }
}
