package com.example.project162.Activity;

import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.project162.Domain.Foods;
import com.example.project162.Helper.ManagmentCart;
import com.example.project162.Helper.ManagmentFavorite;
import com.example.project162.Helper.NotificationHelper;
import com.example.project162.R;
import com.example.project162.databinding.ActivityDetailBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class DetailActivity extends AppCompatActivity {
    ActivityDetailBinding binding;
    private Foods object;
    private int num = 1;
    private ManagmentCart managmentCart;
    private ManagmentFavorite managmentFavorite;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // --- ASK FOR NOTIFICATION PERMISSION ---
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        getIntentExtra();
        setVariable();

        // --- CHECK IF ADMIN IS VIEWING ---
        checkAdminAccess();
    }

    private void setVariable() {
        binding.backBtn.setOnClickListener(v -> finish());
        managmentCart = new ManagmentCart(this);
        managmentFavorite = new ManagmentFavorite(this);

        Glide.with(DetailActivity.this)
                .load(object.getImagePath())
                .into(binding.pic);

        binding.priceTxt.setText("EGP " + object.getPrice());
        binding.titleTxt.setText(object.getTitle());
        binding.descriptionTxt.setText(object.getDescription());

        // --- NEW: Initialize Total Price and Num Text immediately ---
        binding.totalTxt.setText("EGP " + (num * object.getPrice()));
        binding.numTxt.setText(num + "");
        // ------------------------------------------------------------

        // --- UPDATED RATING LOGIC ---
        binding.rateTxt.setText(object.getStar() + " Rating"); // Updates text
        binding.ratingBar.setRating((float) object.getStar()); // Updates visual stars

        // --- FAVORITE LOGIC ---
        if (managmentFavorite.isFavorite(object)) {
            isFavorite = true;
            binding.favBtn.setImageResource(R.drawable.favorite_red_circle);
        } else {
            isFavorite = false;
            binding.favBtn.setImageResource(R.drawable.favorite_white_circle);
        }

        // --- PLUS/MINUS LOGIC ---
        binding.plusBtn.setOnClickListener(v -> {
            num = num + 1;
            binding.numTxt.setText(num + "");
            // Added space after EGP for better looking text
            binding.totalTxt.setText("EGP " + (num * object.getPrice()));
        });

        binding.minusBtn.setOnClickListener(v -> {
            if (num > 1) {
                num = num - 1;
                binding.numTxt.setText(num + "");
                binding.totalTxt.setText("EGP " + (num * object.getPrice()));
            }
        });

        // --- ADD TO CART ---
        binding.addToCartBtn.setOnClickListener(v -> {
            object.setNumberInCart(num);
            managmentCart.insertFood(object);
            NotificationHelper.showNotification(DetailActivity.this, "Cart Update", object.getTitle() + " added to your basket!");
        });

        // --- FAVORITE CLICK ---
        binding.favBtn.setOnClickListener(v -> {
            if (isFavorite) {
                managmentFavorite.removeFood(object);
                binding.favBtn.setImageResource(R.drawable.favorite_white_circle);
                isFavorite = false;
                Toast.makeText(DetailActivity.this, "Removed from Favorites", Toast.LENGTH_SHORT).show();
            } else {
                managmentFavorite.insertFood(object);
                binding.favBtn.setImageResource(R.drawable.favorite_red_circle);
                isFavorite = true;
                Toast.makeText(DetailActivity.this, "Added to Favorites", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- ADMIN CHECK METHOD ---
    private void checkAdminAccess() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        // IMPORTANT: Ensure this matches the email you are currently testing with
        String ADMIN_EMAIL = "zk28102002@gmail.com";

        if (user != null && user.getEmail() != null) {
            if (user.getEmail().trim().equalsIgnoreCase(ADMIN_EMAIL)) {
                // Reveal the Button
                binding.editFoodBtn.setVisibility(View.VISIBLE);

                // Set Click Listener
                binding.editFoodBtn.setOnClickListener(v -> {
                    Intent intent = new Intent(DetailActivity.this, AdminActivity.class);
                    intent.putExtra("foodToEdit", object);
                    intent.putExtra("isEditMode", true);
                    startActivity(intent);
                });
            }
        }
    }

    private void getIntentExtra() {
        object = (Foods) getIntent().getSerializableExtra("object");
    }
}