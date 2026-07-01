package com.example.b2b;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity2 extends AppCompatActivity {

    // ── UI ─────────────────────────────────────────────────────────────────
    private TextView  toggleCreate, toggleSignIn;
    private TextView  notYou;
    private EditText  emailInputSignIn, passwordInputSignIn;
    private CheckBox  keepSignedIn;
    private Button    signInBtn, biometricsBtn;
    private TextView  forgotPassword, createAccountLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        bindViews();
        setupClickListeners();
        loadSavedEmail();
    }

    private void bindViews() {
        toggleCreate        = findViewById(R.id.toggleCreate);
        toggleSignIn        = findViewById(R.id.toggleSignIn);
        notYou              = findViewById(R.id.notYou);
        emailInputSignIn    = findViewById(R.id.emailInputSignIn);
        passwordInputSignIn = findViewById(R.id.passwordInputSignIn);
        keepSignedIn        = findViewById(R.id.keepSignedIn);
        signInBtn           = findViewById(R.id.signInBtn);
        biometricsBtn       = findViewById(R.id.biometricsBtn);
        forgotPassword      = findViewById(R.id.forgotPassword);
        createAccountLink   = findViewById(R.id.createAccountLink);
    }

    private void loadSavedEmail() {
        SharedPreferences prefs = getSharedPreferences("DevNexus", MODE_PRIVATE);
        String savedEmail = prefs.getString("saved_email", "");
        if (!savedEmail.isEmpty() && emailInputSignIn != null) {
            emailInputSignIn.setText(savedEmail);
        }
    }

    private void setupClickListeners() {

        // Toggle to Create Account
        if (toggleCreate != null) {
            toggleCreate.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity2.this, MainActivity.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            });
        }

        // Already on Sign In
        if (toggleSignIn != null) {
            toggleSignIn.setOnClickListener(v ->
                    Toast.makeText(this, "Already on Sign In", Toast.LENGTH_SHORT).show());
        }

        // Not you — clear email
        if (notYou != null) {
            notYou.setOnClickListener(v -> {
                if (emailInputSignIn != null) emailInputSignIn.setText("");
                SharedPreferences prefs = getSharedPreferences("DevNexus", MODE_PRIVATE);
                prefs.edit().remove("saved_email").apply();
            });
        }

        // Forgot password
        if (forgotPassword != null) {
            forgotPassword.setOnClickListener(v ->
                    Toast.makeText(this, "Password reset link sent to your email.", Toast.LENGTH_SHORT).show());
        }

        // Sign In button
        if (signInBtn != null) {
            signInBtn.setOnClickListener(v -> handleSignIn());
        }

        // Biometrics
        if (biometricsBtn != null) {
            biometricsBtn.setOnClickListener(v -> handleBiometricSignIn());
        }

        // Create Account link
        if (createAccountLink != null) {
            createAccountLink.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity2.this, MainActivity.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            });
        }
    }

    // ── Sign In Logic ──────────────────────────────────────────────────────

    private void handleSignIn() {
        String email    = emailInputSignIn.getText().toString().trim();
        String password = passwordInputSignIn.getText().toString().trim();

        if (email.isEmpty() || !email.contains("@")) {
            emailInputSignIn.setError("Enter a valid email");
            emailInputSignIn.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            passwordInputSignIn.setError("Enter your password");
            passwordInputSignIn.requestFocus();
            return;
        }

        signInBtn.setText("Signing in...");
        signInBtn.setEnabled(false);

        // Save email if "Keep signed in" is checked
        if (keepSignedIn != null && keepSignedIn.isChecked()) {
            SharedPreferences prefs = getSharedPreferences("DevNexus", MODE_PRIVATE);
            prefs.edit().putString("saved_email", email).apply();
        }

        signInBtn.postDelayed(() -> {
            signInBtn.setText("Sign In Securely");
            signInBtn.setEnabled(true);

            Intent intent = new Intent(MainActivity2.this, MainActivity3.class);
            intent.putExtra("user_email", email);
            intent.putExtra("keep_signed_in", keepSignedIn != null && keepSignedIn.isChecked());
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 1500);
    }

    private void handleBiometricSignIn() {
        Toast.makeText(this, "Biometric authentication initiated...", Toast.LENGTH_SHORT).show();

        biometricsBtn.postDelayed(() -> {
            Intent intent = new Intent(MainActivity2.this, MainActivity3.class);
            intent.putExtra("biometric_auth", true);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 1000);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}