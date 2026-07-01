package com.example.b2b;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity5 extends AppCompatActivity {

    // ── UI ─────────────────────────────────────────────────────────────────
    private TextView     tvRoomStatusLabel, tvRoomId;
    private View         viewStatusDot;
    private LinearLayout layoutJoinRoom;
    private EditText     etAccessKeyInput;
    private Button       btnJoinRoom;
    private RecyclerView recyclerChat;
    private TextView     tvTypingIndicator;
    private EditText     etMessageInput;
    private Button       btnSendMessage;
    private Button       btnCloseWipeSession;
    private TextView     tvSha256Hash;
    private FrameLayout  layoutWipeOverlay;
    private TextView     tvWipeStatus, tvWipeDetail;

    // ── State ──────────────────────────────────────────────────────────────
    private ChatAdapter       chatAdapter;
    private List<ChatMessage> messages      = new ArrayList<>();
    private String            roomId;
    private String            validAccessKey;
    private boolean           peerJoined   = false;
    private boolean           sessionWiped = false;

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main5);

        roomId         = getIntent().getStringExtra("ROOM_ID");
        validAccessKey = getIntent().getStringExtra("ACCESS_KEY");

        bindViews();
        setupRecycler();
        setupClickListeners();
        setupTypingWatcher();
        updateRoomHeader();

        // Show join panel only if we have a valid access key from Phase 4
        if (validAccessKey != null && !validAccessKey.isEmpty()) {
            layoutJoinRoom.setVisibility(View.VISIBLE);
            appendSystemMessage("Deal room activated. Enter access key to connect as peer.");
        } else {
            layoutJoinRoom.setVisibility(View.GONE);
            appendSystemMessage("No active session. Please complete Phase 4 (NDA & Signature) first.");
        }
    }

    private void bindViews() {
        tvRoomStatusLabel   = findViewById(R.id.tvRoomStatusLabel);
        tvRoomId            = findViewById(R.id.tvRoomId);
        viewStatusDot       = findViewById(R.id.viewStatusDot);
        layoutJoinRoom      = findViewById(R.id.layoutJoinRoom);
        etAccessKeyInput    = findViewById(R.id.etAccessKeyInput);
        btnJoinRoom         = findViewById(R.id.btnJoinRoom);
        recyclerChat        = findViewById(R.id.recyclerChat);
        tvTypingIndicator   = findViewById(R.id.tvTypingIndicator);
        etMessageInput      = findViewById(R.id.etMessageInput);
        btnSendMessage      = findViewById(R.id.btnSendMessage);
        btnCloseWipeSession = findViewById(R.id.btnCloseWipeSession);
        tvSha256Hash        = findViewById(R.id.tvSha256Hash);
        layoutWipeOverlay   = findViewById(R.id.layoutWipeOverlay);
        tvWipeStatus        = findViewById(R.id.tvWipeStatus);
        tvWipeDetail        = findViewById(R.id.tvWipeDetail);
    }

    private void setupRecycler() {
        chatAdapter = new ChatAdapter(messages);
        recyclerChat.setLayoutManager(new LinearLayoutManager(this));
        recyclerChat.setAdapter(chatAdapter);
    }

    private void updateRoomHeader() {
        if (tvRoomId != null)
            tvRoomId.setText(roomId != null && !roomId.isEmpty() ? "ID: " + roomId : "ID: —");
    }

    private void setupClickListeners() {
        if (btnJoinRoom != null)          btnJoinRoom.setOnClickListener(v -> joinRoomWithKey());
        if (btnSendMessage != null)       btnSendMessage.setOnClickListener(v -> sendMessage());
        if (btnCloseWipeSession != null)  btnCloseWipeSession.setOnClickListener(v -> closeAndWipeSession());
    }

    // ── Step 2: Join Room ──────────────────────────────────────────────────

    private void joinRoomWithKey() {
        String enteredKey = etAccessKeyInput.getText().toString().trim();
        if (enteredKey.isEmpty()) {
            etAccessKeyInput.setError("Paste the access key first.");
            return;
        }
        if (validAccessKey != null && enteredKey.equals(validAccessKey)) {
            peerJoined = true;
            layoutJoinRoom.setVisibility(View.GONE);
            if (tvRoomStatusLabel != null) {
                tvRoomStatusLabel.setText("Both parties connected");
                tvRoomStatusLabel.setTextColor(getResources().getColor(android.R.color.holo_green_light, null));
            }
            appendSystemMessage("Peer joined the secure deal room. NDA is in effect.");
            Toast.makeText(this, "Peer connected. Room is live.", Toast.LENGTH_SHORT).show();
            handler.postDelayed(() ->
                            simulatePeerMessage("Hello, I have reviewed and signed the NDA. Ready to proceed with the deal terms."),
                    1500);
        } else {
            etAccessKeyInput.setError("Invalid access key.");
            Toast.makeText(this, "Access key does not match.", Toast.LENGTH_SHORT).show();
        }
    }

    // ── Step 3: Chat ───────────────────────────────────────────────────────

    private void sendMessage() {
        if (sessionWiped) {
            Toast.makeText(this, "Session has been wiped.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!peerJoined) {
            Toast.makeText(this, "Waiting for peer to join with access key.", Toast.LENGTH_SHORT).show();
            return;
        }
        String text = etMessageInput.getText().toString().trim();
        if (text.isEmpty()) return;

        addMessage(new ChatMessage(text, ChatMessage.TYPE_SELF, getCurrentTime()));
        etMessageInput.setText("");
        recyclerChat.scrollToPosition(messages.size() - 1);

        handler.postDelayed(() -> {
            if (tvTypingIndicator != null) tvTypingIndicator.setVisibility(View.VISIBLE);
            handler.postDelayed(() -> {
                if (tvTypingIndicator != null) tvTypingIndicator.setVisibility(View.GONE);
                simulatePeerMessage("Acknowledged. Proceeding with the deal terms.");
            }, 1500);
        }, 800);
    }

    private void simulatePeerMessage(String text) {
        addMessage(new ChatMessage(text, ChatMessage.TYPE_PEER, getCurrentTime()));
        recyclerChat.scrollToPosition(messages.size() - 1);
    }

    private void appendSystemMessage(String text) {
        addMessage(new ChatMessage(text, ChatMessage.TYPE_SYSTEM, getCurrentTime()));
        recyclerChat.scrollToPosition(messages.size() - 1);
    }

    private void addMessage(ChatMessage msg) {
        messages.add(msg);
        chatAdapter.notifyItemInserted(messages.size() - 1);
    }

    private void setupTypingWatcher() {
        if (etMessageInput == null) return;
        etMessageInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    // ── Step 4: Close & Wipe ──────────────────────────────────────────────

    private void closeAndWipeSession() {
        if (sessionWiped) return;

        if (layoutWipeOverlay != null) layoutWipeOverlay.setVisibility(View.VISIBLE);
        if (tvWipeStatus != null) tvWipeStatus.setText("Scrubbing session data...");
        if (tvWipeDetail != null) tvWipeDetail.setText("Generating SHA-256 audit hash...");
        if (btnSendMessage != null) btnSendMessage.setEnabled(false);
        if (btnCloseWipeSession != null) btnCloseWipeSession.setEnabled(false);

        handler.postDelayed(() -> {
            String sessionPayload = buildSessionPayload();
            final String auditHash = generateSha256(sessionPayload);

            if (tvWipeDetail != null) tvWipeDetail.setText("SHA-256: " + auditHash);
            if (tvWipeStatus != null) tvWipeStatus.setText("Clearing messages...");

            handler.postDelayed(() -> {
                int count = messages.size();
                messages.clear();
                chatAdapter.notifyDataSetChanged();
                sessionWiped = true;

                if (layoutWipeOverlay != null) layoutWipeOverlay.setVisibility(View.GONE);
                if (tvSha256Hash != null) {
                    tvSha256Hash.setText("Audit Hash: " + auditHash);
                    tvSha256Hash.setVisibility(View.VISIBLE);
                }
                if (tvRoomStatusLabel != null) {
                    tvRoomStatusLabel.setText("Session Wiped");
                    tvRoomStatusLabel.setTextColor(
                            getResources().getColor(android.R.color.holo_red_light, null));
                }
                Toast.makeText(MainActivity5.this,
                        count + " messages scrubbed. Hash logged.", Toast.LENGTH_LONG).show();
            }, 1500);
        }, 1200);
    }

    private String buildSessionPayload() {
        StringBuilder sb = new StringBuilder();
        sb.append("ROOM:").append(roomId).append("\n");
        for (ChatMessage msg : messages) {
            sb.append(msg.type).append("|")
                    .append(msg.timestamp).append("|")
                    .append(msg.text).append("\n");
        }
        return sb.toString();
    }

    private String generateSha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return "hash-error";
        }
    }

    private String getCurrentTime() {
        return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }

    // ══════════════════════════════════════════════════════════════════════
    // ChatMessage model
    // ══════════════════════════════════════════════════════════════════════

    static class ChatMessage {
        static final int TYPE_SELF   = 0;
        static final int TYPE_PEER   = 1;
        static final int TYPE_SYSTEM = 2;

        String text; int type; String timestamp;

        ChatMessage(String text, int type, String timestamp) {
            this.text = text; this.type = type; this.timestamp = timestamp;
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // RecyclerView Adapter
    // ══════════════════════════════════════════════════════════════════════

    static class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

        private final List<ChatMessage> data;
        ChatAdapter(List<ChatMessage> data) { this.data = data; }

        @Override public int getItemViewType(int position) { return data.get(position).type; }

        @Override
        public ChatViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            float density = parent.getContext().getResources().getDisplayMetrics().density;
            int pad = (int) (12 * density);

            TextView tv = new TextView(parent.getContext());
            tv.setPadding(pad, pad / 2, pad, pad / 2);
            tv.setTextSize(14);
            tv.setMaxWidth((int) (parent.getWidth() * 0.75));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 6, 0, 6);
            tv.setLayoutParams(lp);

            LinearLayout row = new LinearLayout(parent.getContext());
            row.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            row.setPadding(pad, 0, pad, 0);
            row.addView(tv);
            return new ChatViewHolder(row, tv);
        }

        @Override
        public void onBindViewHolder(ChatViewHolder holder, int position) {
            ChatMessage msg = data.get(position);
            holder.tvMessage.setText(msg.text + "  " + msg.timestamp);
            LinearLayout.LayoutParams lp =
                    (LinearLayout.LayoutParams) holder.tvMessage.getLayoutParams();
            switch (msg.type) {
                case ChatMessage.TYPE_SELF:
                    holder.tvMessage.setBackgroundColor(0xFF4F46E5);
                    holder.tvMessage.setTextColor(0xFFFFFFFF);
                    lp.gravity = android.view.Gravity.END;
                    break;
                case ChatMessage.TYPE_PEER:
                    holder.tvMessage.setBackgroundColor(0xFF1F2537);
                    holder.tvMessage.setTextColor(0xFFD1D5DB);
                    lp.gravity = android.view.Gravity.START;
                    break;
                case ChatMessage.TYPE_SYSTEM:
                    holder.tvMessage.setBackgroundColor(0x00000000);
                    holder.tvMessage.setTextColor(0xFF6B7280);
                    holder.tvMessage.setTextSize(11);
                    lp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
                    break;
            }
            holder.tvMessage.setLayoutParams(lp);
        }

        @Override public int getItemCount() { return data.size(); }

        static class ChatViewHolder extends RecyclerView.ViewHolder {
            TextView tvMessage;
            ChatViewHolder(View root, TextView tv) { super(root); tvMessage = tv; }
        }
    }
}