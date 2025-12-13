package com.example.project162.Domain;

import com.google.firebase.database.PropertyName;
import java.io.Serializable;

public class Foods implements Serializable {
    private int Id;
    private String Title;
    private double Price;
    private String ImagePath;
    private int TimeValue;
    private double Star;
    private int CategoryId;
    private String Description;
    private boolean BestFood;
    private int LocationId;
    private int PriceId;
    private int TimeId;
    private int numberInCart;

    public Foods() {
    }

    @Override
    public String toString() {
        return Title;
    }

    // --- FIX: USE @PropertyName TO FORCE UPPERCASE KEYS ---

    @PropertyName("id") // Keep lowercase 'id' for the Admin search fix we just did
    public int getId() { return Id; }
    @PropertyName("id")
    public void setId(int id) { Id = id; }

    @PropertyName("Title")
    public String getTitle() { return Title; }
    @PropertyName("Title")
    public void setTitle(String title) { Title = title; }

    @PropertyName("ImagePath")
    public String getImagePath() { return ImagePath; }
    @PropertyName("ImagePath")
    public void setImagePath(String imagePath) { ImagePath = imagePath; }

    @PropertyName("Price")
    public double getPrice() { return Price; }
    @PropertyName("Price")
    public void setPrice(double price) { Price = price; }

    @PropertyName("TimeValue")
    public int getTimeValue() { return TimeValue; }
    @PropertyName("TimeValue")
    public void setTimeValue(int timeValue) { TimeValue = timeValue; }

    @PropertyName("Star")
    public double getStar() { return Star; }
    @PropertyName("Star")
    public void setStar(double star) { Star = star; }

    @PropertyName("CategoryId") // <--- THIS WAS THE ISSUE
    public int getCategoryId() { return CategoryId; }
    @PropertyName("CategoryId")
    public void setCategoryId(int categoryId) { CategoryId = categoryId; }

    @PropertyName("Description")
    public String getDescription() { return Description; }
    @PropertyName("Description")
    public void setDescription(String description) { Description = description; }

    @PropertyName("BestFood")
    public boolean isBestFood() { return BestFood; }
    @PropertyName("BestFood")
    public void setBestFood(boolean bestFood) { BestFood = bestFood; }

    @PropertyName("LocationId")
    public int getLocationId() { return LocationId; }
    @PropertyName("LocationId")
    public void setLocationId(int locationId) { LocationId = locationId; }

    @PropertyName("PriceId")
    public int getPriceId() { return PriceId; }
    @PropertyName("PriceId")
    public void setPriceId(int priceId) { PriceId = priceId; }

    @PropertyName("TimeId")
    public int getTimeId() { return TimeId; }
    @PropertyName("TimeId")
    public void setTimeId(int timeId) { TimeId = timeId; }

    // NumberInCart is internal, doesn't need strict mapping usually, but good practice
    public int getNumberInCart() { return numberInCart; }
    public void setNumberInCart(int numberInCart) { this.numberInCart = numberInCart; }
}