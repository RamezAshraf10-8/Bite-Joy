package com.example.project162.Activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.RadioButton;

import com.example.project162.Adapter.FoodListAdapter;
import com.example.project162.Domain.Foods;
import com.example.project162.R;
import com.example.project162.databinding.ActivityListFoodsBinding;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class ListFoodsActivity extends BaseActivity {
    ActivityListFoodsBinding binding;
    private RecyclerView.Adapter adapterListFood;
    private int categoryId;
    private String categoryName;
    private String searchText;
    private boolean isSearch;
    private boolean isViewAll;

    // Moved list here so it can be sorted by the filter function
    private ArrayList<Foods> list = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityListFoodsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getIntentExtra();
        initList();
        setVariable();
    }

    private void setVariable() {
        // Filter Button Logic
        binding.filterListBtn.setOnClickListener(v -> showFilterDialog());
    }

    private void initList() {
        DatabaseReference myRef = FirebaseDatabase.getInstance().getReference("Foods");
        binding.progressBar.setVisibility(View.VISIBLE);
        list.clear();
        Query query;

        if (isViewAll) {
            // Case 1: View All -> Get Everything
            query = myRef;
        } else if (isSearch) {
            // Case 2: Search -> Filter by Title
            query = myRef.orderByChild("Title").startAt(searchText).endAt(searchText + "\uf8ff");
        } else {
            // Case 3: Category -> Filter by ID
            query = myRef.orderByChild("CategoryId").equalTo(categoryId);
        }

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot issue : snapshot.getChildren()) {
                        list.add(issue.getValue(Foods.class));
                    }
                    if (list.size() > 0) {
                        binding.foodListView.setLayoutManager(new GridLayoutManager(ListFoodsActivity.this, 2));
                        adapterListFood = new FoodListAdapter(list);
                        binding.foodListView.setAdapter(adapterListFood);
                    }
                }
                binding.progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void getIntentExtra() {
        categoryId = getIntent().getIntExtra("CategoryId", 0);
        categoryName = getIntent().getStringExtra("CategoryName");
        searchText = getIntent().getStringExtra("text");
        isSearch = getIntent().getBooleanExtra("isSearch", false);
        isViewAll = getIntent().getBooleanExtra("isViewAll", false); // Get the new flag

        // Update Title based on mode
        if (isViewAll) {
            binding.titleTxt.setText("All Foods");
        } else if (isSearch) {
            binding.titleTxt.setText("Search: " + searchText);
        } else {
            binding.titleTxt.setText(categoryName);
        }

        binding.backBtn.setOnClickListener(v -> finish());
    }

    // --- NEW: Sorting Logic ---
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
                // Price Low to High
                Collections.sort(list, (o1, o2) -> Double.compare(o1.getPrice(), o2.getPrice()));
                adapterListFood.notifyDataSetChanged();
            } else if (priceHigh.isChecked()) {
                // Price High to Low
                Collections.sort(list, (o1, o2) -> Double.compare(o2.getPrice(), o1.getPrice()));
                adapterListFood.notifyDataSetChanged();
            } else if (rate.isChecked()) {
                // Rating High to Low
                Collections.sort(list, (o1, o2) -> Double.compare(o2.getStar(), o1.getStar()));
                adapterListFood.notifyDataSetChanged();
            }
            dialog.dismiss();
        });
    }
}