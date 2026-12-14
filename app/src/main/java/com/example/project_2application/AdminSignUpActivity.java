package com.example.project_2application;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AdminSignUpActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnSignUp;
    private TextView tvLogin;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_signup);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etEmail = findViewById(R.id.etAdminEmail);
        etPassword = findViewById(R.id.etAdminPassword);
        btnSignUp = findViewById(R.id.btnAdminSignUp);
        tvLogin = findViewById(R.id.tvLoginRedirect);

        btnSignUp.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful() && mAuth.getCurrentUser() != null) {
                        String adminId = mAuth.getCurrentUser().getUid();
                        saveAdminToFirestore(adminId, email);
                    } else {
                        String error = (task.getException() != null) ? task.getException().getMessage() : "Unknown error";
                        Toast.makeText(AdminSignUpActivity.this, "Admin Signup failed: " + error,
                                Toast.LENGTH_LONG).show();
                    }
                });
        });

        tvLogin.setOnClickListener(v -> {
            Intent intent = new Intent(AdminSignUpActivity.this, AdminLoginActivity.class);
            startActivity(intent);
        });
    }

    private void saveAdminToFirestore(String adminId, String email) {
        Map<String, Object> admin = new HashMap<>();
        admin.put("email", email);
        admin.put("role", "admin");
        admin.put("uid", adminId);

        db.collection("admins").document(adminId)
                .set(admin)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(AdminSignUpActivity.this, "Admin Account Created Successfully", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(AdminSignUpActivity.this, AdminLoginActivity.class);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AdminSignUpActivity.this, "Error saving admin data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}

