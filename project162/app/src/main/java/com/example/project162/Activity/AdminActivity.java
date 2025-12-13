package com.example.project162.Activity;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View; // <--- THIS WAS MISSING
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.bumptech.glide.Glide;
import com.example.project162.Domain.Foods;
import com.example.project162.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;

public class AdminActivity extends BaseActivity {
    private ImageView foodImg;
    private EditText titleEt, priceEt, timeEt, starEt, descEt;
    private CheckBox bestFoodCb;
    private Spinner catSpinner;
    private Button saveBtn, deleteBtn;

    private Uri imageUri;
    private DatabaseReference mDatabase;
    private StorageReference mStorage;

    private boolean isEditMode = false;
    private Foods foodToEdit;
    private String oldImageUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        mDatabase = FirebaseDatabase.getInstance().getReference("Foods");
        mStorage = FirebaseStorage.getInstance().getReference("FoodImages");

        initViews();
        setupSpinner();

        // 1. CHECK MODE
        if (getIntent().getBooleanExtra("isEditMode", false)) {
            isEditMode = true;
            foodToEdit = (Foods) getIntent().getSerializableExtra("foodToEdit");
            fillDataForEdit();
        }

        // 2. Image Picker
        ActivityResultLauncher<Intent> imagePicker = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        imageUri = result.getData().getData();
                        foodImg.setImageURI(imageUri);
                    }
                });

        foodImg.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePicker.launch(intent);
        });

        // 3. Save Logic
        saveBtn.setOnClickListener(v -> {
            if (isEditMode) {
                updateExistingFood();
            } else {
                uploadNewFood();
            }
        });

        // 4. Delete Logic
        deleteBtn.setOnClickListener(v -> confirmDelete());
    }

    private void fillDataForEdit() {
        saveBtn.setText("Update Product");
        deleteBtn.setVisibility(View.VISIBLE); // Now this will work!

        titleEt.setText(foodToEdit.getTitle());
        priceEt.setText(String.valueOf(foodToEdit.getPrice()));
        timeEt.setText(String.valueOf(foodToEdit.getTimeValue()));

        // Pre-fill Rating
        starEt.setText(String.valueOf(foodToEdit.getStar()));

        descEt.setText(foodToEdit.getDescription());
        bestFoodCb.setChecked(foodToEdit.isBestFood());

        if (foodToEdit.getCategoryId() < catSpinner.getCount()) {
            catSpinner.setSelection(foodToEdit.getCategoryId());
        }

        oldImageUrl = foodToEdit.getImagePath();
        Glide.with(this).load(oldImageUrl).into(foodImg);
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Product")
                .setMessage("Are you sure you want to delete this item permanently?")
                .setPositiveButton("Yes, Delete", (dialog, which) -> deleteFromDatabase())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteFromDatabase() {
        mDatabase.orderByChild("id").equalTo(foodToEdit.getId())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (DataSnapshot child : snapshot.getChildren()) {
                                child.getRef().removeValue().addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        finishAndToast("Item Deleted");
                                    } else {
                                        Toast.makeText(AdminActivity.this, "Delete Failed", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                        } else {
                            Toast.makeText(AdminActivity.this, "Error: Item not found", Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) { }
                });
    }

    private void initViews() {
        foodImg = findViewById(R.id.foodImg);
        titleEt = findViewById(R.id.titleEt);
        priceEt = findViewById(R.id.priceEt);
        timeEt = findViewById(R.id.timeEt);
        starEt = findViewById(R.id.starEt);
        descEt = findViewById(R.id.descEt);
        bestFoodCb = findViewById(R.id.bestFoodCb);
        catSpinner = findViewById(R.id.catSpinner);
        saveBtn = findViewById(R.id.saveBtn);
        deleteBtn = findViewById(R.id.deleteBtn);
    }

    private void setupSpinner() {
        ArrayList<String> categories = new ArrayList<>();
        categories.add("0 - Pizza");
        categories.add("1 - Burger");
        categories.add("2 - Chicken");
        categories.add("3 - Sushi");
        categories.add("4 - Meat");
        categories.add("5 - Hotdog");
        categories.add("6 - Drink");
        categories.add("7 - More");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        catSpinner.setAdapter(adapter);
    }

    private void uploadNewFood() {
        if (imageUri == null) {
            Toast.makeText(this, "Please select an image first", Toast.LENGTH_SHORT).show();
            return;
        }
        uploadImageAndSave(true);
    }

    private void updateExistingFood() {
        if (imageUri != null) {
            uploadImageAndSave(false);
        } else {
            saveToDatabase(oldImageUrl, false);
        }
    }

    private void uploadImageAndSave(boolean isNew) {
        Toast.makeText(this, "Uploading Image...", Toast.LENGTH_SHORT).show();
        StorageReference fileRef = mStorage.child(System.currentTimeMillis() + ".jpg");

        fileRef.putFile(imageUri).addOnSuccessListener(taskSnapshot -> {
            fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                saveToDatabase(uri.toString(), isNew);
            });
        }).addOnFailureListener(e -> Toast.makeText(AdminActivity.this, "Upload Failed", Toast.LENGTH_SHORT).show());
    }

    private void saveToDatabase(String imageUrl, boolean isNew) {
        try {
            String title = titleEt.getText().toString();
            double price = Double.parseDouble(priceEt.getText().toString());
            int time = Integer.parseInt(timeEt.getText().toString());

            double star;
            String starInput = starEt.getText().toString();
            if (starInput.isEmpty()) {
                star = 4.5;
            } else {
                star = Double.parseDouble(starInput);
            }

            String desc = descEt.getText().toString();
            boolean isBestFood = bestFoodCb.isChecked();

            String selectedCat = catSpinner.getSelectedItem().toString();
            int catId = Integer.parseInt(selectedCat.split(" - ")[0]);

            Foods food;
            if (isNew) {
                food = new Foods();
                food.setLocationId(1);
            } else {
                food = foodToEdit;
            }

            food.setTitle(title);
            food.setPrice(price);
            food.setTimeValue(time);
            food.setStar(star);
            food.setDescription(desc);
            food.setBestFood(isBestFood);
            food.setImagePath(imageUrl);
            food.setCategoryId(catId);

            if (isNew) {
                String key = mDatabase.push().getKey();
                int intId = Math.abs(key.hashCode());
                food.setId(intId);

                mDatabase.child(key).setValue(food).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        finishAndToast("Product Added!");
                    } else {
                        Toast.makeText(AdminActivity.this, "Add Failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });

            } else {
                mDatabase.orderByChild("id").equalTo(food.getId())
                        .addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                if (snapshot.exists()) {
                                    for (DataSnapshot child : snapshot.getChildren()) {
                                        child.getRef().setValue(food).addOnCompleteListener(task -> {
                                            if (task.isSuccessful()) {
                                                finishAndToast("Product Updated!");
                                            } else {
                                                Toast.makeText(AdminActivity.this, "Update Failed", Toast.LENGTH_LONG).show();
                                            }
                                        });
                                    }
                                } else {
                                    Toast.makeText(AdminActivity.this, "Error: Item not found", Toast.LENGTH_LONG).show();
                                }
                            }
                            @Override
                            public void onCancelled(@NonNull DatabaseError error) { }
                        });
            }

        } catch (Exception e) {
            Toast.makeText(this, "Error: Check fields. " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void finishAndToast(String message) {
        Toast.makeText(AdminActivity.this, message, Toast.LENGTH_SHORT).show();
        startActivity(new Intent(AdminActivity.this, MainActivity.class));
        finish();
    }
}