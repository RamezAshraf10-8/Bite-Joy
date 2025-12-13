package com.example.project162.Activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.content.Context; // Needed for SharedPreferences
import android.content.Intent;
import android.content.SharedPreferences; // Needed for SharedPreferences
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.project162.R;
import com.example.project162.databinding.ActivitySignupBinding;
import com.example.project162.Helper.NotificationHelper;

// --- GOOGLE IMPORTS ---
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

// --- FACEBOOK IMPORTS ---
import com.facebook.AccessToken;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.login.LoginManager;
import com.facebook.login.LoginResult;

// --- FIREBASE AUTH IMPORTS ---
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FacebookAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.auth.OAuthProvider;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Arrays;

public class SignupActivity extends BaseActivity {
    ActivitySignupBinding binding;
    private GoogleSignInClient mGoogleSignInClient;
    private CallbackManager mCallbackManager;
    private static final int RC_SIGN_IN = 9001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // --- 1. SETUP GOOGLE SIGN IN OPTIONS ---
        String webClientId = "224027477308-jseai99m8mgnsopvomocn4t3dm651ljl.apps.googleusercontent.com";
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(webClientId)
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        // --- 2. SETUP FACEBOOK ---
        mCallbackManager = CallbackManager.Factory.create();

        // --- CHECK NOTIFICATIONS PERMISSION ---
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        setVariable();
    }

    private void setVariable() {
        // --- GOOGLE SIGN IN CLICK ---
        binding.google.setOnClickListener(v -> {
            signInWithGoogle();
        });

        // --- FACEBOOK SIGN IN CLICK ---
        binding.facebook.setOnClickListener(v -> {
            LoginManager.getInstance().logInWithReadPermissions(SignupActivity.this, Arrays.asList("email", "public_profile"));
            LoginManager.getInstance().registerCallback(mCallbackManager, new FacebookCallback<LoginResult>() {
                @Override
                public void onSuccess(LoginResult loginResult) {
                    handleFacebookAccessToken(loginResult.getAccessToken());
                }
                @Override
                public void onCancel() {
                    Toast.makeText(SignupActivity.this, "Facebook Login Cancelled", Toast.LENGTH_SHORT).show();
                }
                @Override
                public void onError(FacebookException error) {
                    Toast.makeText(SignupActivity.this, "Facebook Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        // --- TWITTER SIGN IN CLICK ---
        binding.twitter.setOnClickListener(v -> {
            OAuthProvider.Builder provider = OAuthProvider.newBuilder("twitter.com");
            mAuth.startActivityForSignInWithProvider(this, provider.build())
                    .addOnSuccessListener(authResult -> handleTwitterSuccess(authResult))
                    .addOnFailureListener(e -> Toast.makeText(SignupActivity.this, "Twitter Login Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });


        // --- EMAIL/PASSWORD SIGN UP ---
        binding.signupBtn.setOnClickListener(v -> {
            String username = binding.userEdt.getText().toString();
            String email = binding.emailEdt.getText().toString();
            String password = binding.passEdt.getText().toString();

            // Validation
            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(SignupActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 6) {
                Toast.makeText(SignupActivity.this, "Your password must be 6 characters", Toast.LENGTH_SHORT).show();
                NotificationHelper.showNotification(SignupActivity.this, "Input Error", "Password must be at least 6 characters.");
                return;
            }

            // Create Account
            mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(SignupActivity.this, task -> {
                if (task.isSuccessful()) {
                    Log.i(TAG, "onComplete:");
                    // Save the manually entered username AND pass the password so we can save it for biometrics
                    saveUserToDatabase(mAuth.getCurrentUser(), username, password);
                } else {
                    Log.i(TAG, "failure: " + task.getException());
                    String errorMsg = task.getException() != null ? task.getException().getMessage() : "Unknown Error";
                    NotificationHelper.showNotification(SignupActivity.this, "Signup Failed", errorMsg);
                    Toast.makeText(SignupActivity.this, "Authentication failed", Toast.LENGTH_SHORT).show();
                }
            });
        });

        // --- GO TO LOGIN PAGE ---
        binding.loginBtn.setOnClickListener(v -> {
            startActivity(new Intent(SignupActivity.this, LoginActivity.class));
        });
    }

    // ================= HELPER METHODS =================

    // --- FACEBOOK HANDLER ---
    private void handleFacebookAccessToken(AccessToken token) {
        AuthCredential credential = FacebookAuthProvider.getCredential(token.getToken());
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        String name = (user.getDisplayName() != null) ? user.getDisplayName() : "Facebook User";
                        // Note: We cannot save password for social login, only email/pass login works with your Biometric logic
                        saveUserToDatabase(user, name, null);
                    } else {
                        Toast.makeText(SignupActivity.this, "Facebook Auth Failed.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // --- TWITTER HANDLER ---
    private void handleTwitterSuccess(AuthResult authResult) {
        FirebaseUser user = authResult.getUser();
        String name = (user.getDisplayName() != null) ? user.getDisplayName() : "Twitter User";
        saveUserToDatabase(user, name, null);
    }

    // --- GOOGLE HANDLER ---
    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        mCallbackManager.onActivityResult(requestCode, resultCode, data);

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
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        String googleName = user.getDisplayName();
                        if (googleName == null) googleName = "Google User";

                        saveUserToDatabase(user, googleName, null);

                    } else {
                        Toast.makeText(SignupActivity.this, "Authentication Failed.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // --- UPDATED: Save User & Cache Credentials for Biometrics ---
    private void saveUserToDatabase(FirebaseUser user, String username, String password) {
        String uid = user.getUid();
        DatabaseReference myRef = FirebaseDatabase.getInstance().getReference("Users").child(uid);

        // 1. Save Name to Database
        myRef.child("Name").setValue(username);

        // 2. Save Credentials to SharedPreferences (So Biometrics works immediately next time)
        // We only do this if 'password' is not null (meaning they signed up with Email/Pass)
        if (password != null && !password.isEmpty()) {
            SharedPreferences sharedPreferences = getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("rememberMe", true);
            editor.putString("email", user.getEmail());
            editor.putString("password", password);
            editor.apply();
        }

        NotificationHelper.showNotification(SignupActivity.this, "Welcome " + username + "!", "Login successful.");

        startActivity(new Intent(SignupActivity.this, MainActivity.class));
        finish();
    }
}