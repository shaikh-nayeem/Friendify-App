package com.example.project_2application;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AccountActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private ImageView ivProfile;
    private EditText etOldPassword, etNewPassword;
    private android.widget.TextView tvUserName;
    private FirebaseAuth mAuth;
    private com.google.firebase.firestore.FirebaseFirestore db;
    private com.google.firebase.storage.FirebaseStorage storage;
    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        mAuth = FirebaseAuth.getInstance();
        db = com.google.firebase.firestore.FirebaseFirestore.getInstance();
        storage = com.google.firebase.storage.FirebaseStorage.getInstance();

        ivProfile = findViewById(R.id.ivProfile);
        tvUserName = findViewById(R.id.tvUserName);
        etOldPassword = findViewById(R.id.etOldPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        Button btnChangePassword = findViewById(R.id.btnChangePassword);

        // Load User Data
        loadUserData();

        // Click photo to View or Change
        ivProfile.setOnClickListener(v -> showPhotoOptions());

        // Change Password Logic
        btnChangePassword.setOnClickListener(v -> {
            String oldPass = etOldPassword.getText().toString().trim();
            String newPass = etNewPassword.getText().toString().trim();

            if (oldPass.isEmpty() || newPass.isEmpty()) {
                Toast.makeText(this, "Please fill both password fields", Toast.LENGTH_SHORT).show();
                return;
            }

            com.google.firebase.auth.FirebaseUser user = mAuth.getCurrentUser();
            if (user != null && user.getEmail() != null) {
                com.google.firebase.auth.AuthCredential credential = com.google.firebase.auth.EmailAuthProvider.getCredential(user.getEmail(), oldPass);

                user.reauthenticate(credential).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        user.updatePassword(newPass).addOnCompleteListener(updateTask -> {
                            if (updateTask.isSuccessful()) {
                                Toast.makeText(AccountActivity.this, "Password updated successfully!", Toast.LENGTH_SHORT).show();
                                etOldPassword.setText("");
                                etNewPassword.setText("");
                            } else {
                                Toast.makeText(AccountActivity.this, "Error: " + updateTask.getException().getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
                    } else {
                        Toast.makeText(AccountActivity.this, "Authentication failed. Check old password.", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        setupNavigation();
    }

    private void loadUserData() {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users").document(uid).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String name = documentSnapshot.getString("name");
                String profileUrl = documentSnapshot.getString("profileUrl");

                if (name != null) tvUserName.setText(name);
                if (profileUrl != null && !profileUrl.isEmpty()) {
                    com.bumptech.glide.Glide.with(this)
                            .load(profileUrl)
                            .placeholder(R.drawable.my_photo)
                            .into(ivProfile);
                }
            }
        });
    }

    private void showPhotoOptions() {
        String[] options = {"View Photo", "Change Photo"};
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Profile Photo")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        viewFullPhoto();
                    } else {
                        openGallery();
                    }
                })
                .show();
    }

    private void viewFullPhoto() {
        android.app.Dialog dialog = new android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        ImageView imageView = new ImageView(this);
        imageView.setImageDrawable(ivProfile.getDrawable());
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        dialog.setContentView(imageView);
        imageView.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            ivProfile.setImageURI(selectedImageUri);
            uploadProfilePicture(selectedImageUri);
        }
    }

    private void uploadProfilePicture(Uri imageUri) {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();
        
        Toast.makeText(this, "Updating profile picture...", Toast.LENGTH_SHORT).show();

        com.google.firebase.storage.StorageReference ref = storage.getReference().child("profiles/" + uid + ".jpg");
        ref.putFile(imageUri).addOnSuccessListener(taskSnapshot -> ref.getDownloadUrl().addOnSuccessListener(uri -> {
            db.collection("users").document(uid).update("profileUrl", uri.toString())
                    .addOnSuccessListener(aVoid -> Toast.makeText(AccountActivity.this, "Profile updated!", Toast.LENGTH_SHORT).show());
        })).addOnFailureListener(e -> Toast.makeText(AccountActivity.this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void setupNavigation() {
        findViewById(R.id.layoutJoinGroup).setOnClickListener(v -> 
            startActivity(new Intent(this, JoinGroupsActivity.class)));

        findViewById(R.id.layoutFeedback).setOnClickListener(v -> 
            startActivity(new Intent(this, FeedbackActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
