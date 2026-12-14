package com.example.project_2application;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class AdminReportsActivity extends AppCompatActivity {

    private RecyclerView rvReports;
    private ReportsAdapter adapter;
    private List<Report> reportList;
    private FirebaseFirestore db;
    private TextView tvTitle;
    private String viewType = "REPORTS"; // Default view

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_reports);

        db = FirebaseFirestore.getInstance();
        rvReports = findViewById(R.id.rvReports);
        tvTitle = findViewById(R.id.tvReportsTitle);
        
        // Check if we should show Feedback or Reports
        if (getIntent().hasExtra("VIEW_TYPE")) {
            viewType = getIntent().getStringExtra("VIEW_TYPE");
        }

        if ("FEEDBACK".equals(viewType)) {
            tvTitle.setText("Feedback Forms");
        } else {
            tvTitle.setText("User Reports");
        }

        rvReports.setLayoutManager(new LinearLayoutManager(this));
        
        reportList = new ArrayList<>();
        adapter = new ReportsAdapter(reportList);
        rvReports.setAdapter(adapter);

        loadData();

        findViewById(R.id.btnBackDashboard).setOnClickListener(v -> finish());
    }

    private void loadData() {
        String collectionPath = "FEEDBACK".equals(viewType) ? "feedback" : "reports";
        
        db.collection(collectionPath)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    reportList.clear();
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        Report report = new Report();
                        report.setId(document.getId());
                        
                        if ("FEEDBACK".equals(viewType)) {
                            // Map Feedback fields to Report model for display
                            String emoji = document.getString("emoji");
                            String issue = document.getString("issue");
                            String comment = document.getString("comment");
                            report.setReason("Emoji: " + (emoji != null ? emoji : "None"));
                            report.setDetails("Issue: " + issue + "\nComment: " + comment);
                        } else {
                            report.setReason(document.getString("reason"));
                            report.setDetails(document.getString("details"));
                        }
                        
                        report.setTimestamp(document.getTimestamp("timestamp"));
                        reportList.add(report);
                    }
                    adapter.notifyDataSetChanged();
                    
                    if (reportList.isEmpty()) {
                        Toast.makeText(this, "No " + viewType.toLowerCase() + " found.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
    }
}
