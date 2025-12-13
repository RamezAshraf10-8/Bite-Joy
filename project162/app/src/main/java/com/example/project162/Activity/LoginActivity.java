package com.example.project162.Activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import com.example.project162.Helper.BiometricAuth; // IMPORT THIS
import com.example.project162.R;
import com.example.project162.databinding.ActivityLoginBinding;
import com.example.project162.Helper.NotificationHelper;

// --- GOOGLE IMPORTS ---
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;

// --- FACEBOOK IMPORTS ---
import com.facebook.AccessToken;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.login.LoginManager;
import com.facebook.login.LoginResult;

// --- FIREBASE IMPORTS ---
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FacebookAuthProvider;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.auth.OAuthProvider;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Arrays;

public class LoginActivity extends BaseActivity {
    ActivityLoginBinding binding;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "LoginPrefs";

    // Auth Tools
    private GoogleSignInClient mGoogleSignInClient;
    private CallbackManager mCallbackManager;
    private static final int RC_SIGN_IN = 9001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 1. SETUP GOOGLE SIGN IN OPTIONS
        String webClientId = "224027477308-jseai99m8mgnsopvomocn4t3dm651ljl.apps.googleusercontent.com";
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(webClientId)
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        // 2. SETUP FACEBOOK
        mCallbackManager = CallbackManager.Factory.create();

        // 3. Permissions & Prefs
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        checkRememberMe();
        setVariable();
    }

    private void checkRememberMe() {
        boolean isRemembered = sharedPreferences.getBoolean("rememberMe", false);
        if (isRemembered) {
            String savedEmail = sharedPreferences.getString("email", "");
            String savedPass = sharedPreferences.getString("password", "");

            binding.userEdt.setText(savedEmail);
            binding.passEdt.setText(savedPass);

            if (binding.rememberMeCb != null) {
                binding.rememberMeCb.setChecked(true);
            }
        }
    }

    private void setVariable() {
        // --- GOOGLE CLICK ---
        binding.google.setOnClickListener(v -> signInWithGoogle());

        // --- FACEBOOK CLICK ---
        binding.facebook.setOnClickListener(v -> {
            LoginManager.getInstance().logInWithReadPermissions(LoginActivity.this, Arrays.asList("email", "public_profile"));
            LoginManager.getInstance().registerCallback(mCallbackManager, new FacebookCallback<LoginResult>() {
                @Override
                public void onSuccess(LoginResult loginResult) {
                    handleFacebookAccessToken(loginResult.getAccessToken());
                }
                @Override
                public void onCancel() {
                    Toast.makeText(LoginActivity.this, "Facebook Login Cancelled", Toast.LENGTH_SHORT).show();
                }
                @Override
                public void onError(FacebookException error) {
                    Toast.makeText(LoginActivity.this, "Facebook Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });

        // --- TWITTER CLICK ---
        binding.twitter.setOnClickListener(v -> {
            OAuthProvider.Builder provider = OAuthProvider.newBuilder("twitter.com");
            Task<AuthResult> pendingResultTask = mAuth.getPendingAuthResult();
            if (pendingResultTask != null) {
                pendingResultTask
                        .addOnSuccessListener(authResult -> handleTwitterSuccess(authResult))
                        .addOnFailureListener(e -> Toast.makeText(LoginActivity.this, "Twitter Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            } else {
                mAuth.startActivityForSignInWithProvider(this, provider.build())
                        .addOnSuccessListener(authResult -> handleTwitterSuccess(authResult))
                        .addOnFailureListener(e -> Toast.makeText(LoginActivity.this, "Twitter Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });

        // --- EMAIL LOGIN CLICK ---
        binding.loginBtn.setOnClickListener(v -> {
            String email = binding.userEdt.getText().toString();
            String password = binding.passEdt.getText().toString();

            if (!email.isEmpty() && !password.isEmpty()) {
                performLogin(email, password);
            } else {
                Toast.makeText(LoginActivity.this, "Please fill username and password", Toast.LENGTH_SHORT).show();
            }
        });

        // --- NEW: BIOMETRIC (FINGERPRINT) LOGIN ---
        // Ensure you have an ImageView with ID 'fingerprintBtn' in activity_login.xml
        binding.fingerprintBtn.setOnClickListener(v -> {
            BiometricAuth.authenticate(LoginActivity.this, new BiometricAuth.AuthListener() {
                @Override
                public void onSuccess() {

                    // Biometric Verified. Now try to login with saved data.
                    String savedEmail = sharedPreferences.getString("email", "");
                    String savedPass = sharedPreferences.getString("password", "");

                    if (!savedEmail.isEmpty() && !savedPass.isEmpty()) {
                        Toast.makeText(LoginActivity.this, "Biometric Verified. Logging in...", Toast.LENGTH_SHORT).show();
                        performLogin(savedEmail, savedPass);
                    } else {
                        Toast.makeText(LoginActivity.this, "Please login manually once to save credentials.", Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailed() {
                    // Toast is handled in Helper
                }
            });
        });

        binding.signupBtn.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignupActivity.class));
        });

        // Forgot Password Logic
        binding.forgotBtn.setOnClickListener(v -> {
            final EditText resetMail = new EditText(v.getContext());
            AlertDialog.Builder passwordResetDialog = new AlertDialog.Builder(v.getContext());
            passwordResetDialog.setTitle("Reset Password?");
            passwordResetDialog.setMessage("Enter your email to receive reset link.");
            passwordResetDialog.setView(resetMail);

            passwordResetDialog.setPositiveButton("Yes", (dialog, which) -> {
                String mail = resetMail.getText().toString();
                if (!mail.isEmpty()) {
                    mAuth.sendPasswordResetEmail(mail).addOnSuccessListener(unused -> {
                        Toast.makeText(LoginActivity.this, "Reset Link Sent.", Toast.LENGTH_SHORT).show();
                    }).addOnFailureListener(e -> {
                        Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                }
            });
            passwordResetDialog.setNegativeButton("No", (dialog, which) -> {});
            passwordResetDialog.create().show();
        });
    }

    // Extracted Login Logic to reuse it for Biometrics
    private void performLogin(String email, String password) {
        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(LoginActivity.this, task -> {
            if (task.isSuccessful()) {
                handleLoginSuccess(email, password);
            } else {
                NotificationHelper.showNotification(LoginActivity.this, "Login Failed", "Authentication failed.");
                Toast.makeText(LoginActivity.this, "Authentication failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleLoginSuccess(String email, String password) {
        if (email != null && password != null) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            boolean isChecked = false;
            if (binding.rememberMeCb != null) isChecked = binding.rememberMeCb.isChecked();

            // NOTE: For Biometrics to work next time, we force save if the user logged in successfully
            // or you can stick to only saving if checkbox is checked.
            // For now, I will respect the Checkbox.
            if (isChecked) {
                editor.putBoolean("rememberMe", true);
                editor.putString("email", email);
                editor.putString("password", password);
            } else {
                editor.clear();
            }
            editor.apply();
        }
        NotificationHelper.showNotification(LoginActivity.this, "Welcome Back", "Login Successful!");
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        finish();
    }

    // ================= FACEBOOK LOGIC =================
    private void handleFacebookAccessToken(AccessToken token) {
        AuthCredential credential = FacebookAuthProvider.getCredential(token.getToken());
        mAuth.signInWithCredential(credential).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                FirebaseUser user = mAuth.getCurrentUser();
                String name = (user.getDisplayName() != null) ? user.getDisplayName() : "Facebook User";
                saveUserToDatabase(user, name);
            } else {
                Toast.makeText(LoginActivity.this, "Facebook Auth Failed.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ================= TWITTER LOGIC =================
    private void handleTwitterSuccess(AuthResult authResult) {
        FirebaseUser user = authResult.getUser();
        String name = (user.getDisplayName() != null) ? user.getDisplayName() : "Twitter User";
        saveUserToDatabase(user, name);
    }

    // ================= GOOGLE LOGIC =================
    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Pass result to Facebook SDK
        mCallbackManager.onActivityResult(requestCode, resultCode, data);

        // Pass result to Google SDK
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                Toast.makeText(this, "Google sign in failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                FirebaseUser user = mAuth.getCurrentUser();
                String googleName = (user.getDisplayName() != null) ? user.getDisplayName() : "Google User";
                saveUserToDatabase(user, googleName);
            } else {
                Toast.makeText(LoginActivity.this, "Google Auth Failed.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ================= DATABASE HELPER =================
    private void saveUserToDatabase(FirebaseUser user, String username) {
        String uid = user.getUid();
        DatabaseReference myRef = FirebaseDatabase.getInstance().getReference("Users").child(uid);
        myRef.child("Name").setValue(username);
        handleLoginSuccess(null, null);
    }
}