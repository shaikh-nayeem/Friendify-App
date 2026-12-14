package com.example.project_2application;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class FilterActivity extends AppCompatActivity {

    private TextView tvAgeValue, tvDistanceValue, tvSelectedLanguage, tvSelectedAdvanced;
    private Button btnMale, btnFemale;
    private ImageButton btnNext;
    private String selectedGender = "";
    private int selectedAge = 18;
    private int selectedDistance = 0;
    private String[] languages = {"English", "Malay", "Bangla", "Hindi", "Mandarin"};
    private String[] advancedFilters = {"Verified Profile Only", "Active Users", "New Users", "Near Me"};
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        tvAgeValue = findViewById(R.id.tvAgeValue);
        tvDistanceValue = findViewById(R.id.tvDistanceValue);
        tvSelectedLanguage = (TextView) ((android.widget.LinearLayout)findViewById(R.id.cardLanguage)).getChildAt(0);
        tvSelectedAdvanced = (TextView) ((android.widget.LinearLayout)findViewById(R.id.cardAdvanced)).getChildAt(0);

        btnMale = findViewById(R.id.btnMale);
        btnFemale = findViewById(R.id.btnFemale);
        btnNext = findViewById(R.id.btnNext);

        SeekBar seekAge = findViewById(R.id.seekAge);
        SeekBar seekDistance = findViewById(R.id.seekDistance);

        btnMale.setOnClickListener(v -> selectGender("Male"));
        btnFemale.setOnClickListener(v -> selectGender("Female"));

        seekAge.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedAge = 18 + progress;
                tvAgeValue.setText("Between 18 and " + selectedAge);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekDistance.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedDistance = progress;
                tvDistanceValue.setText("Upto " + selectedDistance + " kms away");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        findViewById(R.id.cardLanguage).setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Select Language");
            builder.setItems(languages, (dialog, which) -> {
                tvSelectedLanguage.setText(languages[which]);
            });
            builder.show();
        });

        findViewById(R.id.cardAdvanced).setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Set Advanced Filter");
            builder.setItems(advancedFilters, (dialog, which) -> {
                tvSelectedAdvanced.setText(advancedFilters[which]);
            });
            builder.show();
        });

        btnNext.setOnClickListener(v -> {
            if (selectedGender.isEmpty()) {
                Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
                return;
            }
            saveFiltersToFirebase();
        });
    }

    private void saveFiltersToFirebase() {
        String userId = mAuth.getCurrentUser().getUid();
        Map<String, Object> filters = new HashMap<>();
        filters.put("gender", selectedGender);
        filters.put("maxAge", selectedAge);
        filters.put("distance", selectedDistance);
        filters.put("language", tvSelectedLanguage.getText().toString());
        filters.put("advancedFilter", tvSelectedAdvanced.getText().toString());

        db.collection("users").document(userId).update(filters)
                .addOnSuccessListener(aVoid -> {
                    startActivity(new Intent(FilterActivity.this, MatchOptionsActivity.class));
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error saving filters", Toast.LENGTH_SHORT).show());
    }

    private void selectGender(String gender) {
        selectedGender = gender;
        if (gender.equals("Male")) {
            btnMale.setBackgroundResource(R.drawable.black_round_btn);
            btnMale.setTextColor(getResources().getColor(R.color.white));
            btnFemale.setBackgroundResource(R.drawable.gray_round_btn);
            btnFemale.setTextColor(getResources().getColor(R.color.black));
        } else {
            btnFemale.setBackgroundResource(R.drawable.black_round_btn);
            btnFemale.setTextColor(getResources().getColor(R.color.white));
            btnMale.setBackgroundResource(R.drawable.gray_round_btn);
            btnMale.setTextColor(getResources().getColor(R.color.black));
        }
    }
}