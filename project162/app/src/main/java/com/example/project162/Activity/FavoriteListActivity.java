package com.example.project162.Activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.os.Bundle;
import android.view.View;

// UPDATED: Imported FoodListAdapter instead of PopularAdapter
import com.example.project162.Adapter.FoodListAdapter;
import com.example.project162.Helper.ManagmentFavorite;
import com.example.project162.databinding.ActivityFavoriteListBinding;

public class FavoriteListActivity extends AppCompatActivity {
    ActivityFavoriteListBinding binding;
    private ManagmentFavorite managmentFavorite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFavoriteListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        managmentFavorite = new ManagmentFavorite(this);

        // We do not run initList() here. We run it in onResume()
        // so the list updates if you delete an item and come back.

        binding.backBtn.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        initList();
    }

    private void initList() {
        // 1. Set the layout manager (Vertical list)
        binding.favView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));

        // 2. UPDATED: Use FoodListAdapter
        // Make sure your FoodListAdapter constructor accepts (ArrayList<Foods>)
        FoodListAdapter adapter = new FoodListAdapter(managmentFavorite.getListFavorite());
        binding.favView.setAdapter(adapter);

        // 3. Handle Empty State
        if (managmentFavorite.getListFavorite().isEmpty()) {
            binding.emptyTxt.setVisibility(View.VISIBLE);
            binding.favView.setVisibility(View.GONE);
        } else {
            binding.emptyTxt.setVisibility(View.GONE);
            binding.favView.setVisibility(View.VISIBLE);
        }
    }
}