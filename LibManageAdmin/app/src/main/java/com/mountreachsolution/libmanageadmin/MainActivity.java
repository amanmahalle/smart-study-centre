package com.mountreachsolution.libmanageadmin;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import java.util.concurrent.Executor;

public class MainActivity extends AppCompatActivity {

    ImageView logo;

    private SharedPreferences userPrefs;
    private SharedPreferences lockPrefs;

    private String savedPin;
    private boolean isPinLock, isFingerprintLock;

    Executor executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        logo = findViewById(R.id.iv_splash_logo);

        // Fade animation
        logo.startAnimation(android.view.animation.AnimationUtils.loadAnimation(this, R.anim.fade_in));

        // Initialize shared preferences
        userPrefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        lockPrefs = getSharedPreferences("AppLock", MODE_PRIVATE);

        // Load lock settings
        savedPin = lockPrefs.getString("pinCode", "");
        isPinLock = lockPrefs.getBoolean("is_pin_enabled", false);
        isFingerprintLock = lockPrefs.getBoolean("is_fingerprint_enabled", false);

        executor = ContextCompat.getMainExecutor(this);

        // Splash delay
        new Handler().postDelayed(this::checkLoginStatusAndRedirect, 3000);
    }

    private void checkLoginStatusAndRedirect() {

        boolean isLoggedIn = userPrefs.getBoolean("isLoggedIn", false);

        // Not logged in → WelcomePage
        if (!isLoggedIn) {
            startActivity(new Intent(MainActivity.this, Welcomepage.class));
            finish();
            return;
        }

        // Read the lock type
        String lockType = lockPrefs.getString("lockType", "none");

        switch (lockType) {

            case "fingerprint":
                authenticateFingerprint();
                break;

            case "pin":
                showPinVerificationDialog();
                break;

            default:
                goToHome();
                break;
        }
    }

    // ------------------------------------------------------------------
    // Fingerprint Authentication
    // ------------------------------------------------------------------
    private void authenticateFingerprint() {

        BiometricManager biometricManager = BiometricManager.from(this);
        int canAuth = biometricManager.canAuthenticate();

        if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
            if (isPinLock) {
                showPinVerificationDialog();  // fallback
            } else {
                goToHome();
            }
            return;
        }

        BiometricPrompt.AuthenticationCallback callback =
                new BiometricPrompt.AuthenticationCallback() {

                    @Override
                    public void onAuthenticationSucceeded(
                            @NonNull BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        goToHome();
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        super.onAuthenticationFailed();
                        Toast.makeText(MainActivity.this,
                                "Fingerprint not recognized", Toast.LENGTH_SHORT).show();
                    }
                };

        BiometricPrompt biometricPrompt = new BiometricPrompt(this, executor, callback);

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Unlock App")
                .setSubtitle("Use your fingerprint to continue")
                .setNegativeButtonText("Cancel")
                .build();

        biometricPrompt.authenticate(promptInfo);
    }

    // ------------------------------------------------------------------
    // PIN Authentication
    // ------------------------------------------------------------------
    private void showPinVerificationDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter 4-digit PIN");

        final EditText pinInput = new EditText(this);
        pinInput.setHint("Enter PIN");
        pinInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pinInput.setMaxLines(1);

        builder.setView(pinInput);
        builder.setCancelable(false);

        builder.setPositiveButton("Verify", (dialog, which) -> {
            String enteredPin = pinInput.getText().toString().trim();

            if (enteredPin.equals(savedPin)) {
                goToHome();
            } else {
                Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
                showPinVerificationDialog();  // retry
            }
        });

        builder.show();
    }

    // ------------------------------------------------------------------
    // Redirect to Home Page
    // ------------------------------------------------------------------
    private void goToHome() {
        startActivity(new Intent(MainActivity.this, HomePage.class));
        finish();
    }
}
