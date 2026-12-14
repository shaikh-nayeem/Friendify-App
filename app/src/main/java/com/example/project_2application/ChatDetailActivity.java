package com.example.project_2application;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class ChatDetailActivity extends AppCompatActivity {

    private RecyclerView rvMessages;
    private ChatAdapter adapter;
    private List<ChatMessage> chatMessages;
    private EditText etMessage;
    private ImageView ivSend;
    private TextView tvUserName;
    private DatabaseReference chatRef;
    private String senderId, receiverId, userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_detail);

        // 1. Authentication Check
        senderId = FirebaseAuth.getInstance().getUid();
        if (senderId == null) {
            Toast.makeText(this, "Session expired. Please login.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 2. Get Data from Intent
        userName = getIntent().getStringExtra("userName");
        receiverId = getIntent().getStringExtra("userId");
        if (userName == null) userName = "Alisha";
        if (receiverId == null) receiverId = "Alisha_123";

        // 3. Initialize Views
        rvMessages = findViewById(R.id.rvMessages);
        etMessage = findViewById(R.id.etMessage);
        ivSend = findViewById(R.id.ivSend);
        tvUserName = findViewById(R.id.tvUserName);

        if (tvUserName != null) {
            tvUserName.setText(userName);
        }

        // 4. Setup RecyclerView with "Real Messenger" behavior
        chatMessages = new ArrayList<>();
        adapter = new ChatAdapter(chatMessages);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true); // Always show latest at bottom
        rvMessages.setLayoutManager(layoutManager);
        rvMessages.setAdapter(adapter);

        // 5. Firebase Reference
        String chatRoom = getChatRoomId(senderId, receiverId);
        chatRef = FirebaseDatabase.getInstance().getReference("chats").child(chatRoom);

        // 6. Send Button Logic
        ivSend.setOnClickListener(v -> sendMessage());

        // 7. Back & Menu
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.ic_menu).setOnClickListener(this::showPopupMenu);

        listenForMessages();
    }

    private String getChatRoomId(String id1, String id2) {
        if (id1.compareTo(id2) < 0) return id1 + "_" + id2;
        else return id2 + "_" + id1;
    }

    private void sendMessage() {
        String msgText = etMessage.getText().toString().trim();
        if (msgText.isEmpty()) return;

        // Clear input immediately for better feel
        etMessage.setText("");

        ChatMessage message = new ChatMessage(senderId, receiverId, msgText, System.currentTimeMillis());
        
        // Save to Firebase
        chatRef.push().setValue(message).addOnFailureListener(e -> {
            Toast.makeText(this, "Message failed to send", Toast.LENGTH_SHORT).show();
            etMessage.setText(msgText); // Restore text on failure
        });
    }

    private void listenForMessages() {
        chatRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                chatMessages.clear();
                
                // Real Messenger behavior: Always show a welcome if it's a new interaction
                chatMessages.add(new ChatMessage(receiverId, senderId, "Hi!", 0));
                chatMessages.add(new ChatMessage(receiverId, senderId, "Hello, how are you?", 1));

                // Add real messages from database
                if (snapshot.exists()) {
                    for (DataSnapshot data : snapshot.getChildren()) {
                        ChatMessage cm = data.getValue(ChatMessage.class);
                        if (cm != null) chatMessages.add(cm);
                    }
                }
                
                adapter.notifyDataSetChanged();
                // Smooth scroll to the latest message
                rvMessages.post(() -> {
                    if (chatMessages.size() > 0) {
                        rvMessages.smoothScrollToPosition(chatMessages.size() - 1);
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ChatDetailActivity.this, "Connection Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showPopupMenu(View view) {
        PopupMenu popup = new PopupMenu(this, view);
        popup.getMenu().add(0, 1, 0, R.string.report_user);
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) {
                Intent intent = new Intent(this, ChatActivity.class);
                intent.putExtra("reportedUserId", receiverId);
                intent.putExtra("reportedUserName", userName);
                startActivity(intent);
                return true;
            }
            return false;
        });
        popup.show();
    }
}
