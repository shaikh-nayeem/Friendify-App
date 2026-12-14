package com.example.project_2application;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class AdminDashboardActivity extends AppCompatActivity {

    private LinearLayout userListContainer;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        db = FirebaseFirestore.getInstance();
        userListContainer = findViewById(R.id.userListContainer);

        loadUsers();

        // Button to View Feedback Forms
        findViewById(R.id.btnFeedbackForm).setOnClickListener(v -> {
            Intent intent = new Intent(this, AdminReportsActivity.class);
            intent.putExtra("VIEW_TYPE", "FEEDBACK");
            startActivity(intent);
        });

        // Next button -> Go to all Reports
        findViewById(R.id.btnNextDashboard).setOnClickListener(v -> {
            Intent intent = new Intent(this, AdminReportsActivity.class);
            startActivity(intent);
        });
    }

    private void loadUsers() {
        db.collection("users").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                userListContainer.removeAllViews();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    String name = document.getString("name");
                    String email = document.getString("email");
                    String userId = document.getId();
                    String selfieUrl = document.getString("selfieUrl");
                    addUserRow(name, email, userId, selfieUrl);
                }
            } else {
                Toast.makeText(this, "Failed to load users", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addUserRow(String name, String email, String userId, String selfieUrl) {
        View rowView = LayoutInflater.from(this).inflate(R.layout.item_user_row, userListContainer, false);

        TextView tvName = rowView.findViewById(R.id.tvUserName);
        TextView tvEmail = rowView.findViewById(R.id.tvUserEmail);
        ImageView imgUser = rowView.findViewById(R.id.imgUser);
        Button btnEdit = rowView.findViewById(R.id.btnEditUser);
        Button btnDelete = rowView.findViewById(R.id.btnDeleteUser);

        tvName.setText(name);
        tvEmail.setText(email);

        if (selfieUrl != null && !selfieUrl.isEmpty()) {
            Glide.with(this).load(selfieUrl).into(imgUser);
        }

        btnEdit.setOnClickListener(v -> {
            Toast.makeText(this, "Edit " + name, Toast.LENGTH_SHORT).show();
        });

        btnDelete.setOnClickListener(v -> {
            db.collection("users").document(userId).delete()
                    .addOnSuccessListener(aVoid -> {
                        userListContainer.removeView(rowView);
                        Toast.makeText(this, name + " deleted", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Error deleting user", Toast.LENGTH_SHORT).show());
        });

        userListContainer.addView(rowView);
    }
}
