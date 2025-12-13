package com.example.project162.Helper;

import android.content.Context;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import java.util.concurrent.Executor;

public class BiometricAuth {

    public interface AuthListener {
        void onSuccess();
        void onFailed();
    }

    public static void authenticate(Context context, AuthListener listener) {
        BiometricManager biometricManager = BiometricManager.from(context);

        // 1. CHECK IF DEVICE IS READY
        switch (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            case BiometricManager.BIOMETRIC_SUCCESS:
                // Good to go
                break;
            case BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE:
                Toast.makeText(context, "Error: This device has no fingerprint sensor.", Toast.LENGTH_LONG).show();
                listener.onFailed();
                return;
            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
                Toast.makeText(context, "Error: Sensor is currently busy/unavailable.", Toast.LENGTH_SHORT).show();
                listener.onFailed();
                return;
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                // THIS IS THE MOST COMMON ERROR
                Toast.makeText(context, "Error: No fingerprint saved in Phone Settings.", Toast.LENGTH_LONG).show();
                listener.onFailed();
                return;
            case BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED:
                Toast.makeText(context, "Error: Security update required.", Toast.LENGTH_LONG).show();
                listener.onFailed();
                return;
        }

        // 2. SETUP THE EXECUTOR
        Executor executor = ContextCompat.getMainExecutor(context);

        // 3. SETUP THE CALLBACK
        BiometricPrompt biometricPrompt = new BiometricPrompt((FragmentActivity) context,
                executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                // Shows the specific system error
                Toast.makeText(context, "Auth Error: " + errString, Toast.LENGTH_SHORT).show();
                listener.onFailed();
            }

            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                listener.onSuccess();
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                // This happens if the user uses the WRONG finger
                Toast.makeText(context, "Fingerprint not recognized. Try again.", Toast.LENGTH_SHORT).show();
                // We do NOT call listener.onFailed() here, so the dialog stays open for them to try again.
            }
        });

        // 4. SHOW THE DIALOG
        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Biometric Login")
                .setSubtitle("Touch the sensor to log in")
                .setNegativeButtonText("Cancel")
                .build();

        biometricPrompt.authenticate(promptInfo);
    }
}