package com.example.b2b;

import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity3 extends AppCompatActivity {

    private EditText etRequirementBrief;
    private Button btnSubmitAI;
    private ProgressBar progressConfidence, progressStep1, progressStep2, progressStep3, progressStep4;
    private TextView tvConfidenceScore, tvCharCount;
    private TextView tvCostBackend, tvCostWebRTC, tvCostEncryption, tvCostUI, tvCostQA, tvCostTotal;
    private View aiDot;
    private CardView backBtn, roadmapCard, costCard, riskCard, confidenceCard;
    private LinearLayout navAuth, navAIHub, navRegistry, navDealRoom;

    private TextView tagWebRTC, tagE2E, tagNodeJS, tagFileStorage, tagSocketIO, tagAES;
    private TextView tagReactNative, tagPostgreSQL, tagSupabase;
    private List<String> selectedTags = new ArrayList<>();

    private AnimatorSet pulseAnimator;
    private ObjectAnimator dotPulseAnimator;
    private Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main3);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom);
            return insets;
        });

        initViews();
        getUserData();
        setupClickListeners();
        setupTagClickListeners();
        setupCharacterCounter();
        startAIDotAnimation();
        animateConfidenceScore();
        animateCardsOnLoad();
    }

    private void initViews() {
        etRequirementBrief = findViewById(R.id.etRequirementBrief);
        btnSubmitAI        = findViewById(R.id.btnSubmitAI);
        tvCharCount        = findViewById(R.id.tvCharCount);
        progressConfidence = findViewById(R.id.progressConfidence);
        tvConfidenceScore  = findViewById(R.id.tvConfidenceScore);
        progressStep1      = findViewById(R.id.progressStep1);
        progressStep2      = findViewById(R.id.progressStep2);
        progressStep3      = findViewById(R.id.progressStep3);
        progressStep4      = findViewById(R.id.progressStep4);
        tvCostBackend      = findViewById(R.id.costBackend);
        tvCostWebRTC       = findViewById(R.id.costWebRTC);
        tvCostEncryption   = findViewById(R.id.costEncryption);
        tvCostUI           = findViewById(R.id.costUI);
        tvCostQA           = findViewById(R.id.costQA);
        tvCostTotal        = findViewById(R.id.costTotal);
        roadmapCard        = findViewById(R.id.roadmapCard);
        costCard           = findViewById(R.id.costCard);
        riskCard           = findViewById(R.id.riskCard);
        confidenceCard     = findViewById(R.id.confidenceCard);
        backBtn            = findViewById(R.id.backBtn);
        navAuth            = findViewById(R.id.navAuth);
        navAIHub           = findViewById(R.id.navAIHub);
        navRegistry        = findViewById(R.id.navRegistry);
        navDealRoom        = findViewById(R.id.navDealRoom);
        tagWebRTC          = findViewById(R.id.tagWebRTC);
        tagE2E             = findViewById(R.id.tagE2E);
        tagNodeJS          = findViewById(R.id.tagNodeJS);
        tagFileStorage     = findViewById(R.id.tagFileStorage);
        tagSocketIO        = findViewById(R.id.tagSocketIO);
        tagAES             = findViewById(R.id.tagAES);
        tagReactNative     = findViewById(R.id.tagReactNative);
        tagPostgreSQL      = findViewById(R.id.tagPostgreSQL);
        tagSupabase        = findViewById(R.id.tagSupabase);
        aiDot              = findViewById(R.id.aiDot);
    }

    private void getUserData() {
        Intent intent = getIntent();
        if (intent == null) return;
        String userName   = intent.getStringExtra("user_name");
        String userEmail  = intent.getStringExtra("user_email");
        boolean biometric = intent.getBooleanExtra("biometric_auth", false);
        boolean keepSigned= intent.getBooleanExtra("keep_signed_in", false);
        if (userName != null)
            Toast.makeText(this, "Welcome " + userName + "!", Toast.LENGTH_SHORT).show();
        else if (userEmail != null)
            Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show();
        if (biometric)
            Toast.makeText(this, "Biometric authentication successful", Toast.LENGTH_SHORT).show();
        if (keepSigned)
            Toast.makeText(this, "Staying signed in on this device", Toast.LENGTH_SHORT).show();
    }

    private void setupClickListeners() {
        if (btnSubmitAI != null)
            btnSubmitAI.setOnClickListener(v -> handleSubmit());

        if (backBtn != null)
            backBtn.setOnClickListener(v -> {
                startActivity(new Intent(MainActivity3.this, MainActivity2.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            });

        if (navAuth != null)
            navAuth.setOnClickListener(v -> {
                startActivity(new Intent(MainActivity3.this, MainActivity2.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            });

        if (navAIHub != null)
            navAIHub.setOnClickListener(v ->
                    Toast.makeText(this, "Already on AI Hub", Toast.LENGTH_SHORT).show());

        if (navRegistry != null)
            navRegistry.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity3.this, MainActivity6.class);
                intent.putExtra("requirement_brief",
                        etRequirementBrief != null ? etRequirementBrief.getText().toString().trim() : "");
                intent.putStringArrayListExtra("selected_tags", new ArrayList<>(selectedTags));
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            });

        if (navDealRoom != null)
            navDealRoom.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity3.this, MainActivity5.class);
                intent.putExtra("ROOM_ID", "");
                intent.putExtra("ACCESS_KEY", "");
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            });
    }

    private void setupTagClickListeners() {
        setTagListener(tagWebRTC,      "WebRTC",         R.drawable.tag_active_blue);
        setTagListener(tagE2E,         "E2E Encryption", R.drawable.tag_active_purple);
        setTagListener(tagNodeJS,      "Node.js",        R.drawable.tag_active_blue);
        setTagListener(tagFileStorage, "File Storage",   R.drawable.tag_active_amber);
        setTagListener(tagSocketIO,    "Socket.io",      R.drawable.tag_active_blue);
        setTagListener(tagAES,         "AES-256",        R.drawable.tag_active_purple);
        setTagListener(tagReactNative, "React Native",   R.drawable.tag_active_blue);
        setTagListener(tagPostgreSQL,  "PostgreSQL",     R.drawable.tag_active_blue);
        setTagListener(tagSupabase,    "Supabase",       R.drawable.tag_active_blue);

        selectedTags.add("WebRTC");
        selectedTags.add("E2E Encryption");
        selectedTags.add("Node.js");
        selectedTags.add("File Storage");
        selectedTags.add("Socket.io");
        selectedTags.add("AES-256");
    }

    private void setTagListener(TextView tag, String name, int activeDrawable) {
        if (tag == null) return;
        tag.setOnClickListener(v -> {
            if (selectedTags.contains(name)) {
                selectedTags.remove(name);
                tag.setBackgroundResource(R.drawable.tag_inactive);
                tag.setTextColor(ContextCompat.getColor(this, R.color.muted));
            } else {
                selectedTags.add(name);
                tag.setBackgroundResource(activeDrawable);
                if (activeDrawable == R.drawable.tag_active_blue)
                    tag.setTextColor(ContextCompat.getColor(this, R.color.blue));
                else if (activeDrawable == R.drawable.tag_active_purple)
                    tag.setTextColor(ContextCompat.getColor(this, R.color.purple));
                else if (activeDrawable == R.drawable.tag_active_amber)
                    tag.setTextColor(ContextCompat.getColor(this, R.color.amber));
            }
        });
    }

    private void setupCharacterCounter() {
        if (etRequirementBrief == null || tvCharCount == null) return;
        etRequirementBrief.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                tvCharCount.setText(s.length() + " / 500");
            }
        });
    }

    private void handleSubmit() {
        String req = etRequirementBrief != null ? etRequirementBrief.getText().toString().trim() : "";
        if (req.isEmpty()) {
            Toast.makeText(this, "Please enter your project requirement", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedTags.isEmpty()) {
            Toast.makeText(this, "Please select at least one skill tag", Toast.LENGTH_SHORT).show();
            return;
        }
        btnSubmitAI.setText("Processing...");
        btnSubmitAI.setEnabled(false);
        handler.postDelayed(() -> {
            btnSubmitAI.setText("Submit to AI Vetting Engine");
            btnSubmitAI.setEnabled(true);
            Toast.makeText(this, "AI analysis complete!", Toast.LENGTH_LONG).show();
            animateConfidenceScore();
            animateResults();
        }, 2500);
    }

    private void animateCardsOnLoad() {
        animateCard(roadmapCard, 0);
        animateCard(costCard, 200);
        animateCard(riskCard, 400);
        animateCard(confidenceCard, 600);
    }

    private void animateResults() {
        animateCard(roadmapCard, 0);
        animateCard(costCard, 200);
        animateCard(riskCard, 400);
        animateCard(confidenceCard, 600);
    }

    private void animateCard(CardView card, long delay) {
        if (card == null) return;
        card.setAlpha(0f);
        card.animate().alpha(1f).setDuration(600).setStartDelay(delay).start();
    }

    @SuppressLint("ResourceType")
    private void startAIDotAnimation() {
        if (aiDot == null) return;
        try {
            pulseAnimator = (AnimatorSet) AnimatorInflater.loadAnimator(this, R.anim.pulse_animation);
            if (pulseAnimator != null) { pulseAnimator.setTarget(aiDot); pulseAnimator.start(); }
        } catch (Exception e) {
            dotPulseAnimator = ObjectAnimator.ofFloat(aiDot, "alpha", 1f, 0.3f, 1f);
            dotPulseAnimator.setDuration(1500);
            dotPulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
            dotPulseAnimator.start();
        }
    }

    private void animateConfidenceScore() {
        if (progressConfidence == null || tvConfidenceScore == null) return;
        int target = 70 + (int) (Math.random() * 25);
        ValueAnimator anim = ValueAnimator.ofInt(0, target);
        anim.setDuration(1500);
        anim.addUpdateListener(a -> {
            int val = (int) a.getAnimatedValue();
            progressConfidence.setProgress(val);
            tvConfidenceScore.setText(val + "%");
        });
        anim.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (pulseAnimator != null && pulseAnimator.isRunning()) pulseAnimator.cancel();
        if (dotPulseAnimator != null && dotPulseAnimator.isRunning()) dotPulseAnimator.cancel();
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (pulseAnimator != null && pulseAnimator.isRunning()) pulseAnimator.pause();
        if (dotPulseAnimator != null && dotPulseAnimator.isRunning()) dotPulseAnimator.pause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (pulseAnimator != null && pulseAnimator.isPaused()) pulseAnimator.resume();
        if (dotPulseAnimator != null && dotPulseAnimator.isPaused()) dotPulseAnimator.resume();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}