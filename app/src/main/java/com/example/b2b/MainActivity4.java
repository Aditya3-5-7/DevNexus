package com.example.b2b;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.util.Base64;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity4 extends AppCompatActivity {

    // ── UI ─────────────────────────────────────────────────────────────────
    private EditText  etPartyOneName, etPartyTwoName, etNdaScope;
    private Spinner   spinnerNdaDuration;
    private CheckBox  cbMutualNda;

    private TextView  tvAccessKey;
    private Button    btnGenerateKey, btnCopyKey;

    // NDA Agreement Section
    private TextView  tvNdaAgreementText;
    private ScrollView scrollNdaAgreement;
    private CheckBox  cbAgreeNda;
    private TextView  tvAgreementStatus;

    // Signature
    private View      signatureCanvas;
    private Button    btnClearSignature, btnSaveSignature;
    private TextView  tvSignatureStatus;

    // Confirm
    private Button       btnConfirmSignature;
    private LinearLayout layoutRoomStatus;
    private ProgressBar  progressRoomActivation;
    private TextView     tvRoomActivationStatus;

    // ── Drawing State ──────────────────────────────────────────────────────
    private Paint   drawPaint;
    private Path    drawPath;
    private Bitmap  signatureBitmap;
    private Canvas  signatureInternalCanvas;
    private boolean hasDrawing     = false;

    // ── App State ──────────────────────────────────────────────────────────
    private String  generatedAccessKey = null;
    private boolean signatureSaved     = false;
    private boolean ndaAgreed         = false;

    private static final String[] NDA_DURATIONS = {
            "6 Months", "1 Year", "2 Years", "3 Years", "Indefinite"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main4);
        bindViews();
        setupDrawingPaint();
        setupSignatureCanvas();
        setupSpinner();
        setupNdaAgreementSection();
        setupClickListeners();
    }

    // ── Bind ───────────────────────────────────────────────────────────────

    private void bindViews() {
        etPartyOneName         = findViewById(R.id.etPartyOneName);
        etPartyTwoName         = findViewById(R.id.etPartyTwoName);
        etNdaScope             = findViewById(R.id.etNdaScope);
        spinnerNdaDuration     = findViewById(R.id.spinnerNdaDuration);
        cbMutualNda            = findViewById(R.id.cbMutualNda);

        tvAccessKey            = findViewById(R.id.tvAccessKey);
        btnGenerateKey         = findViewById(R.id.btnGenerateKey);
        btnCopyKey             = findViewById(R.id.btnCopyKey);

        signatureCanvas        = findViewById(R.id.signatureCanvas);
        btnClearSignature      = findViewById(R.id.btnClearSignature);
        btnSaveSignature       = findViewById(R.id.btnSaveSignature);
        tvSignatureStatus      = findViewById(R.id.tvSignatureStatus);

        btnConfirmSignature    = findViewById(R.id.btnConfirmSignature);
        layoutRoomStatus       = findViewById(R.id.layoutRoomStatus);
        progressRoomActivation = findViewById(R.id.progressRoomActivation);
        tvRoomActivationStatus = findViewById(R.id.tvRoomActivationStatus);
    }

    // ── NDA Agreement Section (Programmatic) ───────────────────────────────
    // Since activity_main4.xml doesn't have NDA agreement views yet,
    // we generate the NDA text dynamically when user fills Step 1 fields
    // and show it in tvSignatureStatus area. The agreement checkbox (cbMutualNda)
    // is repurposed to also act as the agreement gate.

    private void setupNdaAgreementSection() {
        // When Party 1, Party 2, or Scope changes → update NDA preview
        // We hook into the existing cbMutualNda as the "I agree" gate
        // The actual NDA text is shown via a Toast preview + the checkbox label changes

        // Override cbMutualNda label to be the agreement checkbox
        if (cbMutualNda != null) {
            cbMutualNda.setText("I agree to the Mutual NDA terms between both parties");
            cbMutualNda.setOnCheckedChangeListener((buttonView, isChecked) -> {
                ndaAgreed = isChecked;
                updateAgreementStatus();
            });
        }
    }

    private void updateAgreementStatus() {
        if (tvSignatureStatus == null) return;
        if (!ndaAgreed) {
            tvSignatureStatus.setText("Please agree to the NDA terms above before signing.");
            tvSignatureStatus.setTextColor(0xFFFBBF24);
        } else if (!hasDrawing) {
            tvSignatureStatus.setText("NDA agreed. Now draw your signature below.");
            tvSignatureStatus.setTextColor(0xFF34D399);
        } else if (!signatureSaved) {
            tvSignatureStatus.setText("Signature drawn. Tap Save Signature.");
            tvSignatureStatus.setTextColor(0xFF60A5FA);
        } else {
            tvSignatureStatus.setText("Signature captured and NDA agreed.");
            tvSignatureStatus.setTextColor(0xFF34D399);
        }
    }

    // ── Drawing ────────────────────────────────────────────────────────────

    private void setupDrawingPaint() {
        drawPaint = new Paint();
        drawPaint.setColor(Color.WHITE);
        drawPaint.setAntiAlias(true);
        drawPaint.setStrokeWidth(6f);
        drawPaint.setStyle(Paint.Style.STROKE);
        drawPaint.setStrokeJoin(Paint.Join.ROUND);
        drawPaint.setStrokeCap(Paint.Cap.ROUND);
        drawPath = new Path();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupSignatureCanvas() {
        if (signatureCanvas == null) return;

        signatureCanvas.post(() -> {
            int w = signatureCanvas.getWidth();
            int h = signatureCanvas.getHeight();
            if (w == 0 || h == 0) return;
            signatureBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            signatureInternalCanvas = new Canvas(signatureBitmap);
            signatureInternalCanvas.drawColor(0xFF111827);
        });

        signatureCanvas.setOnTouchListener((v, event) -> {
            if (!ndaAgreed) {
                Toast.makeText(this, "Please agree to the NDA terms first.", Toast.LENGTH_SHORT).show();
                return true;
            }
            if (signatureBitmap == null) {
                int w = v.getWidth(); int h = v.getHeight();
                if (w == 0 || h == 0) return false;
                signatureBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                signatureInternalCanvas = new Canvas(signatureBitmap);
                signatureInternalCanvas.drawColor(0xFF111827);
            }
            float x = event.getX(), y = event.getY();
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    drawPath.moveTo(x, y);
                    hasDrawing = true;
                    break;
                case MotionEvent.ACTION_MOVE:
                    drawPath.lineTo(x, y);
                    signatureInternalCanvas.drawPath(drawPath, drawPaint);
                    v.setBackground(new android.graphics.drawable.BitmapDrawable(getResources(), signatureBitmap));
                    break;
                case MotionEvent.ACTION_UP:
                    drawPath.lineTo(x, y);
                    signatureInternalCanvas.drawPath(drawPath, drawPaint);
                    drawPath.reset();
                    v.setBackground(new android.graphics.drawable.BitmapDrawable(getResources(), signatureBitmap));
                    updateAgreementStatus();
                    break;
            }
            return true;
        });
    }

    private void setupSpinner() {
        if (spinnerNdaDuration == null) return;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, NDA_DURATIONS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerNdaDuration.setAdapter(adapter);
    }

    private void setupClickListeners() {
        if (btnGenerateKey != null)
            btnGenerateKey.setOnClickListener(v -> generateAccessKey());
        if (btnCopyKey != null)
            btnCopyKey.setOnClickListener(v -> copyAccessKeyToClipboard());
        if (btnClearSignature != null)
            btnClearSignature.setOnClickListener(v -> clearSignature());
        if (btnSaveSignature != null)
            btnSaveSignature.setOnClickListener(v -> saveSignature());
        if (btnConfirmSignature != null)
            btnConfirmSignature.setOnClickListener(v -> confirmAndSecureSignature());
    }

    // ── Step 2: Access Key ─────────────────────────────────────────────────

    private void generateAccessKey() {
        SecureRandom random = new SecureRandom();
        byte[] keyBytes = new byte[32];
        random.nextBytes(keyBytes);
        generatedAccessKey = Base64.encodeToString(
                keyBytes, Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);

        if (tvAccessKey != null) tvAccessKey.setText(generatedAccessKey);

        // Show NDA preview toast when key is generated
        showNdaPreview();

        Toast.makeText(this, "Access key generated. Please review the NDA terms.", Toast.LENGTH_LONG).show();
    }

    private void showNdaPreview() {
        String party1 = etPartyOneName != null ? etPartyOneName.getText().toString().trim() : "Party One";
        String party2 = etPartyTwoName != null ? etPartyTwoName.getText().toString().trim() : "Party Two";
        String scope  = etNdaScope    != null ? etNdaScope.getText().toString().trim()    : "the project";
        String duration = spinnerNdaDuration != null
                ? spinnerNdaDuration.getSelectedItem().toString() : "1 Year";
        String date = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());

        String ndaText = "NON-DISCLOSURE AGREEMENT\n\n" +
                "This Agreement is entered into as of " + date + " between:\n\n" +
                "PARTY ONE: " + (party1.isEmpty() ? "[Client / Founder]" : party1) + "\n" +
                "PARTY TWO: " + (party2.isEmpty() ? "[Vetted Developer]" : party2) + "\n\n" +
                "PROJECT SCOPE:\n" + (scope.isEmpty() ? "[Not specified]" : scope) + "\n\n" +
                "DURATION: " + duration + "\n\n" +
                "TERMS:\n" +
                "1. Both parties agree to keep all shared information strictly confidential.\n" +
                "2. Confidential information shall not be disclosed to any third party.\n" +
                "3. All intellectual property discussed remains with the disclosing party.\n" +
                "4. This NDA is legally binding and enforceable under applicable law.\n" +
                "5. Violation of these terms may result in legal action and damages.\n\n" +
                "By checking the agreement box and signing below, both parties agree to\n" +
                "all terms stated in this Non-Disclosure Agreement.\n\n" +
                "Session ID: " + (generatedAccessKey != null
                ? generatedAccessKey.substring(0, 12) + "..." : "—");

        // Show in a dialog
        new android.app.AlertDialog.Builder(this)
                .setTitle("NDA Agreement Preview")
                .setMessage(ndaText)
                .setPositiveButton("I Understand", (dialog, which) -> {
                    if (cbMutualNda != null) {
                        cbMutualNda.setVisibility(View.VISIBLE);
                        Toast.makeText(this,
                                "Check the box below to agree to the NDA terms.",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void copyAccessKeyToClipboard() {
        if (generatedAccessKey == null) {
            Toast.makeText(this, "Generate a key first.", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null)
            cm.setPrimaryClip(ClipData.newPlainText("DevNexus Access Key", generatedAccessKey));
        Toast.makeText(this, "Access key copied to clipboard.", Toast.LENGTH_SHORT).show();
    }

    // ── Step 3: Signature ──────────────────────────────────────────────────

    private void clearSignature() {
        if (signatureInternalCanvas != null) {
            signatureInternalCanvas.drawColor(0xFF111827);
            if (signatureCanvas != null)
                signatureCanvas.setBackground(
                        new android.graphics.drawable.BitmapDrawable(getResources(), signatureBitmap));
        }
        drawPath.reset();
        hasDrawing     = false;
        signatureSaved = false;
        updateAgreementStatus();
    }

    private void saveSignature() {
        if (!ndaAgreed) {
            Toast.makeText(this, "Please agree to the NDA terms first.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!hasDrawing) {
            Toast.makeText(this, "Draw your signature first.", Toast.LENGTH_SHORT).show();
            return;
        }
        signatureSaved = true;
        updateAgreementStatus();
        Toast.makeText(this, "Signature saved successfully.", Toast.LENGTH_SHORT).show();
    }

    // ── Step 4: Confirm & Navigate to Phase 5 ─────────────────────────────

    private void confirmAndSecureSignature() {
        String partyOne = etPartyOneName != null ? etPartyOneName.getText().toString().trim() : "";
        String partyTwo = etPartyTwoName != null ? etPartyTwoName.getText().toString().trim() : "";
        String scope    = etNdaScope     != null ? etNdaScope.getText().toString().trim()     : "";

        if (partyOne.isEmpty()) { etPartyOneName.setError("Required"); return; }
        if (partyTwo.isEmpty()) { etPartyTwoName.setError("Required"); return; }
        if (scope.isEmpty())    { etNdaScope.setError("Required");     return; }
        if (generatedAccessKey == null) {
            Toast.makeText(this, "Generate the access key first.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!ndaAgreed) {
            Toast.makeText(this, "You must agree to the NDA terms before proceeding.", Toast.LENGTH_LONG).show();
            return;
        }
        if (!signatureSaved) {
            Toast.makeText(this, "Save your signature first.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnConfirmSignature.setEnabled(false);
        btnConfirmSignature.setText("Securing...");
        if (layoutRoomStatus != null) layoutRoomStatus.setVisibility(View.VISIBLE);
        if (tvRoomActivationStatus != null)
            tvRoomActivationStatus.setText("Activating secure deal room...");

        String roomId = "ROOM-" + generatedAccessKey.substring(0, 8).toUpperCase();
        btnConfirmSignature.postDelayed(() -> onRoomActivated(roomId), 2000);
    }

    private void onRoomActivated(String roomId) {
        if (progressRoomActivation != null) progressRoomActivation.setVisibility(View.GONE);
        if (tvRoomActivationStatus != null)
            tvRoomActivationStatus.setText("Deal room active. ID: " + roomId);
        btnConfirmSignature.setText("Room Active");
        Toast.makeText(this, "Secure deal room is live! Opening...", Toast.LENGTH_SHORT).show();

        btnConfirmSignature.postDelayed(() -> {
            Intent intent = new Intent(MainActivity4.this, MainActivity5.class);
            intent.putExtra("ROOM_ID", roomId);
            intent.putExtra("ACCESS_KEY", generatedAccessKey);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, 1000);
    }
}