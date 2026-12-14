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

public class AdminLoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvSignUp;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etEmail = findViewById(R.id.etAdminLoginEmail);
        etPassword = findViewById(R.id.etAdminLoginPassword);
        btnLogin = findViewById(R.id.btnAdminLogin);
        tvSignUp = findViewById(R.id.tvSignUpRedirect);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful() && mAuth.getCurrentUser() != null) {
                        checkIfAdmin(mAuth.getCurrentUser().getUid());
                    } else {
                        String error = (task.getException() != null) ? task.getException().getMessage() : "Unknown error";
                        Toast.makeText(AdminLoginActivity.this, "Login failed: " + error,
                                Toast.LENGTH_LONG).show();
                    }
                });
        });

        tvSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(AdminLoginActivity.this, AdminSignUpActivity.class);
            startActivity(intent);
        });
    }

    private void checkIfAdmin(String userId) {
        db.collection("admins").document(userId).get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    Toast.makeText(this, "Admin Login Successful", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(AdminLoginActivity.this, AdminDashboardActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    mAuth.signOut();
                    Toast.makeText(this, "Access Denied: Not an Admin account", Toast.LENGTH_LONG).show();
                }
            })
            .addOnFailureListener(e -> {
                Toast.makeText(this, "Error verifying admin status: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }
}

