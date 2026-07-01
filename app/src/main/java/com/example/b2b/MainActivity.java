package com.example.b2b;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    // ── UI ─────────────────────────────────────────────────────────────────
    private TextView    toggleCreate, toggleSignIn;
    private CardView    clientRoleCard, developerRoleCard;
    private RadioButton clientRadio, developerRadio;
    private EditText    nameInput, emailInput, passwordInput;
    private Button      createAccountBtn;
    private LinearLayout googleSignInBtn;
    private TextView    signInLink;
    private View        pulseRing;

    // ── State ──────────────────────────────────────────────────────────────
    private String selectedRole = "client"; // "client" or "developer"

    // ── Google Sign-In / Firebase ────────────────────────────────────────
    private FirebaseAuth mAuth;
    private GoogleSignInClient googleSignInClient;
    private ActivityResultLauncher<Intent> googleSignInLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();

        // Configure Google Sign-In
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id)) // from google-services.json
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        // Modern replacement for onActivityResult
        googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    Task<GoogleSignInAccount> task =
                            GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                    handleGoogleSignInResult(task);
                }
        );

        bindViews();
        setupToggle();
        setupRoleCards();
        setupClickListeners();
        startPulseAnimation();
    }

    private void bindViews() {
        toggleCreate      = findViewById(R.id.toggleCreate);
        toggleSignIn      = findViewById(R.id.toggleSignIn);
        clientRoleCard    = findViewById(R.id.clientRoleCard);
        developerRoleCard = findViewById(R.id.developerRoleCard);
        clientRadio       = findViewById(R.id.clientRadio);
        developerRadio    = findViewById(R.id.developerRadio);
        nameInput         = findViewById(R.id.nameInput);
        emailInput        = findViewById(R.id.emailInput);
        passwordInput     = findViewById(R.id.passwordInput);
        createAccountBtn  = findViewById(R.id.createAccountBtn);
        googleSignInBtn   = findViewById(R.id.googleSignInBtn);
        signInLink        = findViewById(R.id.signInLink);
        pulseRing         = findViewById(R.id.pulseRing);
    }

    // ── Toggle: Create / Sign In ───────────────────────────────────────────

    private void setupToggle() {
        toggleCreate.setOnClickListener(v -> {
            // Already on Create Account — do nothing
            Toast.makeText(this, "Already on Create Account", Toast.LENGTH_SHORT).show();
        });

        toggleSignIn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MainActivity2.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    // ── Role Cards ─────────────────────────────────────────────────────────

    private void setupRoleCards() {
        clientRoleCard.setOnClickListener(v -> selectRole("client"));
        developerRoleCard.setOnClickListener(v -> selectRole("developer"));
        selectRole("client"); // default
    }

    private void selectRole(String role) {
        selectedRole = role;
        if (role.equals("client")) {
            clientRadio.setChecked(true);
            developerRadio.setChecked(false);
            clientRoleCard.setCardBackgroundColor(0xFF1E3A5F);
            developerRoleCard.setCardBackgroundColor(0xFF1A2040);
        } else {
            clientRadio.setChecked(false);
            developerRadio.setChecked(true);
            clientRoleCard.setCardBackgroundColor(0xFF1A2040);
            developerRoleCard.setCardBackgroundColor(0xFF1E3A5F);
        }
    }

    // ── Click Listeners ────────────────────────────────────────────────────

    private void setupClickListeners() {

        createAccountBtn.setOnClickListener(v -> handleCreateAccount());

        signInLink.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MainActivity2.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        googleSignInBtn.setOnClickListener(v -> {
            Intent signInIntent = googleSignInClient.getSignInIntent();
            googleSignInLauncher.launch(signInIntent);
        });
    }

    private void handleCreateAccount() {
        String name     = nameInput.getText().toString().trim();
        String email    = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (name.isEmpty()) {
            nameInput.setError("Enter your full name");
            nameInput.requestFocus();
            return;
        }
        if (email.isEmpty() || !email.contains("@")) {
            emailInput.setError("Enter a valid email");
            emailInput.requestFocus();
            return;
        }
        if (password.length() < 6) {
            passwordInput.setError("Password must be at least 6 characters");
            passwordInput.requestFocus();
            return;
        }

        // Simulate account creation
        createAccountBtn.setText("Creating...");
        createAccountBtn.setEnabled(false);

        createAccountBtn.postDelayed(() -> {
            createAccountBtn.setText("Create Secured Account");
            createAccountBtn.setEnabled(true);

            // Navigate to MainActivity3 (AI Hub)
            Intent intent = new Intent(MainActivity.this, MainActivity3.class);
            intent.putExtra("user_name", name);
            intent.putExtra("user_email", email);
            intent.putExtra("user_role", selectedRole);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 1500);
    }

    // ── Google Sign-In handling ────────────────────────────────────────────

    private void handleGoogleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);
            firebaseAuthWithGoogle(account);
        } catch (ApiException e) {
            Log.w(TAG, "Google sign in failed", e);
            Toast.makeText(this, "Google sign-in failed. Try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void firebaseAuthWithGoogle(GoogleSignInAccount account) {
        AuthCredential credential = GoogleAuthProvider.getCredential(account.getIdToken(), null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        String name  = account.getDisplayName() != null ? account.getDisplayName() : "";
                        String email = account.getEmail() != null ? account.getEmail() : "";

                        // Navigate to MainActivity3 (AI Hub), same as email sign-up flow
                        Intent intent = new Intent(MainActivity.this, MainActivity3.class);
                        intent.putExtra("user_name", name);
                        intent.putExtra("user_email", email);
                        intent.putExtra("user_role", selectedRole);
                        startActivity(intent);
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
                    } else {
                        Toast.makeText(MainActivity.this,
                                "Authentication failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // ── Pulse Animation ────────────────────────────────────────────────────

    private void startPulseAnimation() {
        if (pulseRing == null) return;
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(pulseRing, "scaleX", 1f, 1.4f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(pulseRing, "scaleY", 1f, 1.4f, 1f);
        ObjectAnimator alpha  = ObjectAnimator.ofFloat(pulseRing, "alpha",  1f, 0.3f, 1f);
        scaleX.setDuration(2000); scaleX.setRepeatCount(ValueAnimator.INFINITE);
        scaleY.setDuration(2000); scaleY.setRepeatCount(ValueAnimator.INFINITE);
        alpha.setDuration(2000);  alpha.setRepeatCount(ValueAnimator.INFINITE);
        scaleX.start(); scaleY.start(); alpha.start();
    }
}