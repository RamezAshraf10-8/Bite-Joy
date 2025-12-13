package com.example.project162.Helper;

import android.content.Context;
import android.widget.Toast;
import com.example.project162.Domain.Foods;
import java.util.ArrayList;

public class ManagmentCart {
    private Context context;
    private TinyDB tinyDB;

    public ManagmentCart(Context context) {
        this.context = context;
        this.tinyDB = new TinyDB(context);
    }

    public void insertFood(Foods item) {
        ArrayList<Foods> listFood = getListCart();
        boolean existAlready = false;
        int n = 0;
        for (int i = 0; i < listFood.size(); i++) {
            if (listFood.get(i).getTitle().equals(item.getTitle())) {
                existAlready = true;
                n = i;
                break;
            }
        }
        if (existAlready) {
            listFood.get(n).setNumberInCart(item.getNumberInCart());
        } else {
            listFood.add(item);
        }
        tinyDB.putListObject("CartList", listFood);
        Toast.makeText(context, "Added to your Cart", Toast.LENGTH_SHORT).show();
    }

    public ArrayList<Foods> getListCart() {
        return tinyDB.getListObject("CartList");
    }

    public void plusNumberItem(ArrayList<Foods> listFood, int position, ChangeNumberItemsListener changeNumberItemsListener) {
        listFood.get(position).setNumberInCart(listFood.get(position).getNumberInCart() + 1);
        tinyDB.putListObject("CartList", listFood);
        changeNumberItemsListener.change();
    }

    public void minusNumberItem(ArrayList<Foods> listFood, int position, ChangeNumberItemsListener changeNumberItemsListener) {
        if (listFood.get(position).getNumberInCart() == 1) {
            listFood.remove(position);
        } else {
            listFood.get(position).setNumberInCart(listFood.get(position).getNumberInCart() - 1);
        }
        tinyDB.putListObject("CartList", listFood);
        changeNumberItemsListener.change();
    }

    public Double getTotalFee() {
        ArrayList<Foods> listFood = getListCart();
        double fee = 0;
        for (int i = 0; i < listFood.size(); i++) {
            fee = fee + (listFood.get(i).getPrice() * listFood.get(i).getNumberInCart());
        }
        return fee;
    }

    public void clearCart() {
        tinyDB.remove("CartList");
        Toast.makeText(context, "Cart Cleared", Toast.LENGTH_SHORT).show();
    }

    public void removeItem(ArrayList<Foods> listFood, int position, ChangeNumberItemsListener changeNumberItemsListener) {
        listFood.remove(position);
        tinyDB.putListObject("CartList", listFood);
        changeNumberItemsListener.change();
    }
}