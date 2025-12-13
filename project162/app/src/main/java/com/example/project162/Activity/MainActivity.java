package com.example.project162.Activity;

import android.Manifest;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.project162.Adapter.BestFoodAdapter;
import com.example.project162.Adapter.CategoryAdapter;
import com.example.project162.Domain.Category;
import com.example.project162.Domain.Foods;
import com.example.project162.Domain.Location;
import com.example.project162.Domain.Price;
import com.example.project162.Domain.Time;
import com.example.project162.R;
import com.example.project162.databinding.ActivityMainBinding;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class MainActivity extends BaseActivity {
    private ActivityMainBinding binding;
    private ArrayList<Foods> foodsList = new ArrayList<>();
    private BestFoodAdapter adapterBestFood;
    private FusedLocationProviderClient fusedLocationClient;
    private FirebaseDatabase database = FirebaseDatabase.getInstance();

    // Default to -1 (Meaning "All")
    private int locId = -1;
    private int timeId = -1;
    private int priceId = -1;

    // Voice Search Launcher
    ActivityResultLauncher<Intent> voiceLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    ArrayList<String> voiceResult = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    if (voiceResult != null && !voiceResult.isEmpty()) {
                        binding.searchEdt.setText(voiceResult.get(0));
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        getLocation();
        initLocation();
        initTime();
        initPrice();
        initBestFood();
        initCategory();
        setVariable();
        setWelcomeName();
    }

    // ... (setWelcomeName, getLocation, onRequestPermissionsResult remain the same) ...
    private void setWelcomeName() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String uid = user.getUid();
            DatabaseReference userRef = database.getReference("Users").child(uid);

            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists() && snapshot.hasChild("Name")) {
                        String savedName = snapshot.child("Name").getValue(String.class);
                        binding.textView14.setText(savedName);
                    } else {
                        String email = user.getEmail();
                        if (email != null) {
                            String[] parts = email.split("@");
                            binding.textView14.setText(parts[0]);
                        }
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) { }
            });
        }
    }

    private void getLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 100);
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> { });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLocation();
            }
        }
    }

    private void setVariable() {
        binding.logoutBtn.setOnClickListener(v -> showAccountActionDialog());

        binding.searchBtn.setOnClickListener(v -> {
            String text = binding.searchEdt.getText().toString();
            if (!text.isEmpty()) {
                Intent intent = new Intent(MainActivity.this, ListFoodsActivity.class);
                intent.putExtra("text", text);
                intent.putExtra("isSearch", true);
                startActivity(intent);
            }
        });

        binding.viewAllBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ListFoodsActivity.class);
            intent.putExtra("isViewAll", true);
            startActivity(intent);
        });

        binding.cartBtn.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CartActivity.class)));
        binding.favBtn.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, FavoriteListActivity.class)));
        binding.filterBtn.setOnClickListener(v -> showFilterDialog());

        binding.voiceBtn.setOnClickListener(v -> {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak food name...");

            try {
                voiceLauncher.launch(intent);
            } catch (Exception e) {
                Toast.makeText(MainActivity.this, "Voice search not supported", Toast.LENGTH_SHORT).show();
            }
        });

        binding.searchEdt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                filterAll();
            }
        });
    }

    private void filterAll() {
        if (foodsList == null || foodsList.isEmpty()) return;

        ArrayList<Foods> filteredList = new ArrayList<>();
        String searchText = binding.searchEdt.getText().toString().toLowerCase();

        for (Foods item : foodsList) {
            boolean matchText = item.getTitle().toLowerCase().contains(searchText);
            boolean matchLoc = (locId == -1 || item.getLocationId() == locId);

            // --- TIME FILTER (Broadened Logic) ---
            boolean matchTime = false;
            if (timeId == -1) {
                matchTime = true;
            } else {
                int timeValue = item.getTimeValue(); // Ensure this getter exists in Foods.java
                // ID 0: 0-20 min
                if (timeId == 0) matchTime = (timeValue <= 20);
                    // ID 1: 20-30 min
                else if (timeId == 1) matchTime = (timeValue > 20 && timeValue <= 30);
                    // ID 2: 30+ min (Covers everything above 30)
                else if (timeId == 2) matchTime = (timeValue > 30);

                    // Fallback for safety if TimeValue is 0 or missing
                else matchTime = (item.getTimeId() == timeId);
            }

            // --- PRICE FILTER (Broadened Logic to close gaps) ---
            boolean matchPrice = false;
            if (priceId == -1) {
                matchPrice = true;
            } else {
                double priceValue = item.getPrice();
                // ID 0: 0 to 60 (Increased to cover small variations)
                if (priceId == 0) matchPrice = (priceValue <= 60);

                    // ID 1: 60 to 150 (Broader range to catch the 90 EGP hotdog)
                else if (priceId == 1) matchPrice = (priceValue > 60 && priceValue <= 150);

                    // ID 2: 150+ (Open ended)
                else if (priceId == 2) matchPrice = (priceValue > 150);
            }

            if (matchText && matchLoc && matchTime && matchPrice) {
                filteredList.add(item);
            }
        }

        if (adapterBestFood != null) {
            adapterBestFood.filterList(filteredList);
        }
    }

    private void initLocation() {
        DatabaseReference myRef = database.getReference("Location");
        ArrayList<Location> list = new ArrayList<>();
        myRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // 1. ADD "ALL" OPTION MANUALLY
                    Location allLoc = new Location();
                    allLoc.setId(-1);
                    allLoc.setLoc("All Locations");
                    list.add(allLoc);

                    for (DataSnapshot issue : snapshot.getChildren()) {
                        list.add(issue.getValue(Location.class));
                    }
                    ArrayAdapter<Location> adapter = new ArrayAdapter<>(MainActivity.this, R.layout.sp_item, list);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.locationSp.setAdapter(adapter);

                    binding.locationSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            Location item = (Location) parent.getItemAtPosition(position);
                            if (item != null) {
                                locId = item.getId();
                                filterAll();
                            }
                        }
                        @Override
                        public void onNothingSelected(AdapterView<?> parent) { }
                    });
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    private void initTime() {
        DatabaseReference myRef = database.getReference("Time");
        ArrayList<Time> list = new ArrayList<>();
        myRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // 1. ADD "ALL" OPTION MANUALLY
                    Time allTime = new Time();
                    allTime.setId(-1);
                    allTime.setValue("All Times");
                    list.add(allTime);

                    for (DataSnapshot issue : snapshot.getChildren()) {
                        list.add(issue.getValue(Time.class));
                    }
                    ArrayAdapter<Time> adapter = new ArrayAdapter<>(MainActivity.this, R.layout.sp_item, list);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.timeSp.setAdapter(adapter);

                    binding.timeSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            Time item = (Time) parent.getItemAtPosition(position);
                            if (item != null) {
                                timeId = item.getId();
                                filterAll();
                            }
                        }
                        @Override
                        public void onNothingSelected(AdapterView<?> parent) { }
                    });
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    private void initPrice() {
        DatabaseReference myRef = database.getReference("Price");
        ArrayList<Price> list = new ArrayList<>();
        myRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // 1. ADD "ALL" OPTION MANUALLY
                    Price allPrice = new Price();
                    allPrice.setId(-1);
                    allPrice.setValue("All Prices");
                    list.add(allPrice);

                    for (DataSnapshot issue : snapshot.getChildren()) {
                        list.add(issue.getValue(Price.class));
                    }
                    ArrayAdapter<Price> adapter = new ArrayAdapter<>(MainActivity.this, R.layout.sp_item, list);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.priceSp.setAdapter(adapter);

                    binding.priceSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            Price item = (Price) parent.getItemAtPosition(position);
                            if (item != null) {
                                priceId = item.getId();
                                filterAll();
                            }
                        }
                        @Override
                        public void onNothingSelected(AdapterView<?> parent) { }
                    });
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    // ... (showAccountActionDialog, showFilterDialog, initBestFood, initCategory remain same) ...
    private void showAccountActionDialog() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String userEmail = "";
        if (user != null && user.getEmail() != null) {
            userEmail = user.getEmail();
        }
        String ADMIN_EMAIL = "zk28102002@gmail.com";
        String[] options;
        if (userEmail.equals(ADMIN_EMAIL)) {
            options = new String[]{"View Order History", "Admin Panel", "Logout"};
        } else {
            options = new String[]{"View Order History", "Logout"};
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Account Actions");
        String[] finalOptions = options;
        builder.setItems(options, (dialog, which) -> {
            String selected = finalOptions[which];
            if (selected.equals("View Order History")) {
                startActivity(new Intent(MainActivity.this, OrderHistoryActivity.class));
            } else if (selected.equals("Admin Panel")) {
                startActivity(new Intent(MainActivity.this, AdminActivity.class));
            } else if (selected.equals("Logout")) {
                FirebaseAuth.getInstance().signOut();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                finish();
            }
        });
        builder.show();
    }

    private void showFilterDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_filter);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM);
        }
        dialog.show();
        dialog.findViewById(R.id.applyFilterBtn).setOnClickListener(v -> {
            RadioButton priceLow = dialog.findViewById(R.id.sortPriceLow);
            RadioButton priceHigh = dialog.findViewById(R.id.sortPriceHigh);
            RadioButton rate = dialog.findViewById(R.id.sortRating);
            if (priceLow.isChecked()) {
                Collections.sort(foodsList, (o1, o2) -> Double.compare(o1.getPrice(), o2.getPrice()));
                adapterBestFood.notifyDataSetChanged();
            } else if (priceHigh.isChecked()) {
                Collections.sort(foodsList, (o1, o2) -> Double.compare(o2.getPrice(), o1.getPrice()));
                adapterBestFood.notifyDataSetChanged();
            } else if (rate.isChecked()) {
                Collections.sort(foodsList, (o1, o2) -> Double.compare(o2.getStar(), o1.getStar()));
                adapterBestFood.notifyDataSetChanged();
            }
            dialog.dismiss();
        });
    }

    private void initBestFood() {
        DatabaseReference myRef = database.getReference("Foods");
        binding.progressBarBestFood.setVisibility(View.VISIBLE);
        foodsList.clear();
        Query query = myRef.orderByChild("BestFood").equalTo(true);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot issue : snapshot.getChildren()) {
                        foodsList.add(issue.getValue(Foods.class));
                    }
                    if (foodsList.size() > 0) {
                        binding.bestFoodView.setLayoutManager(new LinearLayoutManager(MainActivity.this, LinearLayoutManager.HORIZONTAL, false));
                        adapterBestFood = new BestFoodAdapter(foodsList);
                        binding.bestFoodView.setAdapter(adapterBestFood);
                    }
                    binding.progressBarBestFood.setVisibility(View.GONE);
                    filterAll();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.progressBarBestFood.setVisibility(View.GONE);
            }
        });
    }

    private void initCategory() {
        DatabaseReference myRef = database.getReference("Category");
        binding.progressBarCategory.setVisibility(View.VISIBLE);
        ArrayList<Category> list = new ArrayList<>();
        myRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot issue : snapshot.getChildren()) {
                        list.add(issue.getValue(Category.class));
                    }
                    if (list.size() > 0) {
                        binding.categoryView.setLayoutManager(new GridLayoutManager(MainActivity.this, 4));
                        RecyclerView.Adapter adapter = new CategoryAdapter(list);
                        binding.categoryView.setAdapter(adapter);
                    }
                    binding.progressBarCategory.setVisibility(View.GONE);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.progressBarCategory.setVisibility(View.GONE);
            }
        });
    }
}    