package com.example.project_2application;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ExpandableListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatActivity extends AppCompatActivity {

    private ExpandableListView expandableListView;
    private ReportAdapter adapter;
    private List<String> listDataHeader;
    private HashMap<String, List<String>> listDataChild;
    private Button btnSubmit;
    private EditText etDetails;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String selectedReason = "None";
    private String reportedUserId;
    private String reportedUserName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        reportedUserId = getIntent().getStringExtra("reportedUserId");
        reportedUserName = getIntent().getStringExtra("reportedUserName");

        expandableListView = findViewById(R.id.reportExpandableList);
        btnSubmit = findViewById(R.id.btnReport);
        etDetails = findViewById(R.id.etMessage);

        prepareListData();

        adapter = new ReportAdapter();
        expandableListView.setAdapter(adapter);

        expandableListView.setOnChildClickListener((parent, v, groupPosition, childPosition, id) -> {
            selectedReason = listDataChild.get(listDataHeader.get(groupPosition)).get(childPosition);
            Toast.makeText(this, "Selected: " + selectedReason, Toast.LENGTH_SHORT).show();
            return true;
        });

        btnSubmit.setOnClickListener(v -> {
            submitReport();
        });
    }

    private void submitReport() {
        if (mAuth.getCurrentUser() == null) return;

        String details = etDetails.getText().toString();

        Map<String, Object> report = new HashMap<>();
        report.put("reporterId", mAuth.getCurrentUser().getUid());
        report.put("reportedUserId", reportedUserId);
        report.put("reportedUserName", reportedUserName);
        report.put("reason", selectedReason);
        report.put("details", details);
        report.put("timestamp", com.google.firebase.Timestamp.now());

        db.collection("reports").add(report)
            .addOnSuccessListener(documentReference -> {
                Toast.makeText(this, "Report Submitted. Thank you.", Toast.LENGTH_LONG).show();
                finish();
            })
            .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void prepareListData() {
        listDataHeader = new ArrayList<>();
        listDataChild = new HashMap<>();

        // Adding header data
        listDataHeader.add("Harassment or Bullying");
        listDataHeader.add("Scam or Fraud");
        listDataHeader.add("Inappropriate Content");
        listDataHeader.add("Spam");

        // Adding child data for Harassment
        List<String> harassment = new ArrayList<>();
        harassment.add("User is being mean or rude");
        harassment.add("User is threatening me");
        harassment.add("Hate speech");

        // Adding child data for Scam
        List<String> scam = new ArrayList<>();
        scam.add("User is asking for money");
        scam.add("User is offering fake services");
        scam.add("Phishing attempt");

        // Adding child data for Inappropriate
        List<String> inappropriate = new ArrayList<>();
        inappropriate.add("Inappropriate profile photo");
        inappropriate.add("Nudity or sexual content");

        // Adding child data for Spam
        List<String> spam = new ArrayList<>();
        spam.add("Sending repetitive messages");
        spam.add("Promoting other apps/links");

        listDataChild.put(listDataHeader.get(0), harassment);
        listDataChild.put(listDataHeader.get(1), scam);
        listDataChild.put(listDataHeader.get(2), inappropriate);
        listDataChild.put(listDataHeader.get(3), spam);
    }

    private class ReportAdapter extends BaseExpandableListAdapter {

        @Override
        public int getGroupCount() {
            return listDataHeader.size();
        }

        @Override
        public int getChildrenCount(int groupPosition) {
            return listDataChild.get(listDataHeader.get(groupPosition)).size();
        }

        @Override
        public Object getGroup(int groupPosition) {
            return listDataHeader.get(groupPosition);
        }

        @Override
        public Object getChild(int groupPosition, int childPosition) {
            return listDataChild.get(listDataHeader.get(groupPosition)).get(childPosition);
        }

        @Override
        public long getGroupId(int groupPosition) {
            return groupPosition;
        }

        @Override
        public long getChildId(int groupPosition, int childPosition) {
            return childPosition;
        }

        @Override
        public boolean hasStableIds() {
            return false;
        }

        @Override
        public View getGroupView(int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {
            String headerTitle = (String) getGroup(groupPosition);
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(android.R.layout.simple_expandable_list_item_1, null);
            }
            TextView lblListHeader = convertView.findViewById(android.R.id.text1);
            lblListHeader.setText(headerTitle);
            lblListHeader.setTextColor(getResources().getColor(android.R.color.black));
            lblListHeader.setPadding(40, 20, 20, 20);
            return convertView;
        }

        @Override
        public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {
            final String childText = (String) getChild(groupPosition, childPosition);
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(android.R.layout.simple_list_item_single_choice, null);
            }
            TextView txtListChild = convertView.findViewById(android.R.id.text1);
            txtListChild.setText(childText);
            txtListChild.setPadding(80, 20, 20, 20);
            return convertView;
        }

        @Override
        public boolean isChildSelectable(int groupPosition, int childPosition) {
            return true;
        }
    }
}
