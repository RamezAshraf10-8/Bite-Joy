package com.example.project162.Helper;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.project162.Domain.Foods;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class ManagmentFavorite {
    private Context context;
    private SharedPreferences sharedPreferences;

    public ManagmentFavorite(Context context) {
        this.context = context;
        this.sharedPreferences = context.getSharedPreferences("FavoritePref", Context.MODE_PRIVATE);
    }

    public void insertFood(Foods item) {
        ArrayList<Foods> listFood = getListFavorite();
        boolean existAlready = false;

        // Check if item already exists to prevent duplicates
        for (Foods n : listFood) {
            if (n.getTitle().equals(item.getTitle())) {
                existAlready = true;
                break;
            }
        }

        if (!existAlready) {
            listFood.add(item);
            saveList(listFood);
        }
    }

    public void removeFood(Foods item) {
        ArrayList<Foods> listFood = getListFavorite();
        // Look for the item with the same title and remove it
        for (int i = 0; i < listFood.size(); i++) {
            if (listFood.get(i).getTitle().equals(item.getTitle())) {
                listFood.remove(i);
                break;
            }
        }
        saveList(listFood);
    }

    public ArrayList<Foods> getListFavorite() {
        String json = sharedPreferences.getString("FavoriteList", null);
        Gson gson = new Gson();
        ArrayList<Foods> listFood;
        if (json != null) {
            Type type = new TypeToken<ArrayList<Foods>>() {}.getType();
            listFood = gson.fromJson(json, type);
        } else {
            listFood = new ArrayList<>();
        }
        return listFood;
    }

    // Check if a specific item is currently in the list (for the red heart icon)
    public boolean isFavorite(Foods item) {
        ArrayList<Foods> listFood = getListFavorite();
        for (Foods n : listFood) {
            if (n.getTitle().equals(item.getTitle())) {
                return true;
            }
        }
        return false;
    }

    private void saveList(ArrayList<Foods> listFood) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        Gson gson = new Gson();
        String json = gson.toJson(listFood);
        editor.putString("FavoriteList", json);
        editor.apply();
    }
}