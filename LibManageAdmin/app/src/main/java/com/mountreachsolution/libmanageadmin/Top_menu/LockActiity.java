package com.mountreachsolution.libmanageadmin.Top_menu;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.cardview.widget.CardView;

import com.mountreachsolution.libmanageadmin.R;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class LockActiity extends AppCompatActivity {

    CardView cvdigit;
    SharedPreferences prefs;
    SharedPreferences.Editor editor;
    Executor executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lock_actiity);

        cvdigit = findViewById(R.id.lldigit);

        // Use the SAME preferences as MainActivity
        prefs = getSharedPreferences("AppLock", Context.MODE_PRIVATE);
        editor = prefs.edit();
        executor = Executors.newSingleThreadExecutor();

        cvdigit.setOnClickListener(v -> showPinSetupDialog());

    }

    // -----------------------------------------------------------
    // PIN SETUP
    // -----------------------------------------------------------
    private void showPinSetupDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Set 4-Digit PIN");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        EditText pinInput = new EditText(this);
        pinInput.setHint("Enter 4-digit PIN");
        pinInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pinInput.setMaxLines(1);
        pinInput.setEms(4);
        layout.addView(pinInput);

        builder.setView(layout);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String pin = pinInput.getText().toString().trim();

            if (pin.length() == 4) {

                // Save data exactly as MainActivity expects
                editor.putString("pinCode", pin);
                editor.putBoolean("is_pin_enabled", true);
                editor.putString("lockType", "pin");
                editor.apply();

                Toast.makeText(this, "PIN saved successfully!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Enter exactly 4 digits", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    // -----------------------------------------------------------
    // FINGERPRINT SETUP
    // -----------------------------------------------------------
    private void showFingerprintDialog() {

        BiometricManager biometricManager = BiometricManager.from(this);
        int canAuth = biometricManager.canAuthenticate();

        if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
            Toast.makeText(this,
                    "Fingerprint not supported or not set up",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        BiometricPrompt biometricPrompt = new BiometricPrompt(
                this,
                executor,
                new BiometricPrompt.AuthenticationCallback() {

                    @Override
                    public void onAuthenticationSucceeded(
                            @NonNull BiometricPrompt.AuthenticationResult result) {

                        super.onAuthenticationSucceeded(result);

                        // Save fingerprint settings exactly as MainActivity reads
                        editor.putBoolean("is_fingerprint_enabled", true);
                        editor.putString("lockType", "fingerprint");
                        editor.apply();

                        runOnUiThread(() ->
                                Toast.makeText(LockActiity.this,
                                        "Fingerprint Lock Enabled!",
                                        Toast.LENGTH_SHORT).show());
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        super.onAuthenticationFailed();
                        runOnUiThread(() ->
                                Toast.makeText(LockActiity.this,
                                        "Authentication failed",
                                        Toast.LENGTH_SHORT).show());
                    }
                });

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Fingerprint Authentication")
                .setSubtitle("Authenticate to enable fingerprint lock")
                .setNegativeButtonText("Cancel")
                .build();

        biometricPrompt.authenticate(promptInfo);
    }
}
