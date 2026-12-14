package com.example.project_2application;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class ChatListActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);

        // Click Alisha to go to detail chat
        View.OnClickListener chatClickListener = v -> {
            Intent intent = new Intent(this, ChatDetailActivity.class);
            intent.putExtra("userName", "Alisha");
            intent.putExtra("userId", "Alisha_123");
            startActivity(intent);
        };

        if (findViewById(R.id.chatItemAlisha) != null) {
            findViewById(R.id.chatItemAlisha).setOnClickListener(chatClickListener);
        }
        
        if (findViewById(R.id.chatItem2) != null) {
            findViewById(R.id.chatItem2).setOnClickListener(chatClickListener);
        }
        
        if (findViewById(R.id.chatItem3) != null) {
            findViewById(R.id.chatItem3).setOnClickListener(chatClickListener);
        }

        // Next button to Account Activity
        Button btnNext = findViewById(R.id.btnNextToGroups);
        if (btnNext != null) {
            btnNext.setOnClickListener(v -> {
                Intent intent = new Intent(this, AccountActivity.class);
                startActivity(intent);
            });
        }
    }
}
