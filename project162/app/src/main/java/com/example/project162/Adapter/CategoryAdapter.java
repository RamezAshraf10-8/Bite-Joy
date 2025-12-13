package com.example.project162.Adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log; // Import for debugging
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.project162.Activity.ListFoodsActivity;
import com.example.project162.Domain.Category;
import com.example.project162.R;

import java.util.ArrayList;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.viewholder> {
    ArrayList<Category> items;
    Context context;

    public CategoryAdapter(ArrayList<Category> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public CategoryAdapter.viewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View inflate = LayoutInflater.from(parent.getContext()).inflate(R.layout.viewholder_category, parent, false);
        return new viewholder(inflate);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryAdapter.viewholder holder, int position) {
        // Set the name
        holder.titleTxt.setText(items.get(position).getName());

        // Set background color based on position
        switch (position) {
            case 0:
                holder.pic.setBackgroundResource(R.drawable.cat_0_backgroud);
                break;
            case 1:
                holder.pic.setBackgroundResource(R.drawable.cat_1_backgroud);
                break;
            case 2:
                holder.pic.setBackgroundResource(R.drawable.cat_2_backgroud);
                break;
            case 3:
                holder.pic.setBackgroundResource(R.drawable.cat_3_backgroud);
                break;
            case 4:
                holder.pic.setBackgroundResource(R.drawable.cat_4_backgroud);
                break;
            case 5:
                holder.pic.setBackgroundResource(R.drawable.cat_5_backgroud);
                break;
            case 6:
                holder.pic.setBackgroundResource(R.drawable.cat_6_backgroud);
                break;
            case 7:
                holder.pic.setBackgroundResource(R.drawable.cat_7_backgroud);
                break;
        }

        // Get the image path string from the item
        String imagePath = items.get(position).getImagePath();

        // 1. Load Image (Only if path exists)
        if (imagePath != null) {
            int drawableResourceId = holder.itemView.getContext().getResources()
                    .getIdentifier(imagePath, "drawable", holder.itemView.getContext().getPackageName());

            Glide.with(holder.itemView.getContext())
                    .load(drawableResourceId)
                    .into(holder.pic);
        }

        // 2. Set Click Listener (OUTSIDE the if statement so it always works)
        holder.itemView.setOnClickListener(v -> {
            int catId = items.get(position).getId();
            String catName = items.get(position).getName();

            // DEBUG: Print this to Logcat to verify the ID
            Log.d("CategoryClick", "Clicked Category ID: " + catId + " Name: " + catName);

            Intent intent = new Intent(context, ListFoodsActivity.class);
            intent.putExtra("CategoryId", catId);
            intent.putExtra("CategoryName", catName); // Fixed: Pass Name, not ID
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public class viewholder extends RecyclerView.ViewHolder {
        TextView titleTxt;
        ImageView pic;

        public viewholder(@NonNull View itemView) {
            super(itemView);
            titleTxt = itemView.findViewById(R.id.catNameTxt);
            pic = itemView.findViewById(R.id.imgCat);
        }
    }
}