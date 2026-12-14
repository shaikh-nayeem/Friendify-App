package com.example.project_2application;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MatchOptionsActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_options);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        ChipGroup chipGroupInterests = findViewById(R.id.chipGroupInterests);
        ChipGroup chipGroupStatus = findViewById(R.id.chipGroupStatus);
        Button btnStart = findViewById(R.id.btnStart);

        for (int i = 0; i < chipGroupInterests.getChildCount(); i++) {
            Chip chip = (Chip) chipGroupInterests.getChildAt(i);
            chip.setCheckable(true);
        }

        for (int i = 0; i < chipGroupStatus.getChildCount(); i++) {
            Chip chip = (Chip) chipGroupStatus.getChildAt(i);
            chip.setCheckable(true);
        }

        btnStart.setOnClickListener(v -> {
            saveSelectionsToFirebase(chipGroupInterests, chipGroupStatus);
        });
    }

    private void saveSelectionsToFirebase(ChipGroup interestsGroup, ChipGroup statusGroup) {
        List<String> selectedInterests = new ArrayList<>();
        for (int id : interestsGroup.getCheckedChipIds()) {
            Chip chip = findViewById(id);
            selectedInterests.add(chip.getText().toString());
        }

        List<String> selectedStatus = new ArrayList<>();
        for (int id : statusGroup.getCheckedChipIds()) {
            Chip chip = findViewById(id);
            selectedStatus.add(chip.getText().toString());
        }

        String userId = mAuth.getCurrentUser().getUid();
        Map<String, Object> data = new HashMap<>();
        data.put("interests", selectedInterests);
        data.put("status", selectedStatus);

        db.collection("users").document(userId).update(data)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Preferences saved!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MatchOptionsActivity.this, ProfileActivity.class);
                    startActivity(intent);
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error saving preferences", Toast.LENGTH_SHORT).show());
    }
}
