package com.example.wearit.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;

@Entity(primaryKeys = {"clothingItemId", "date"},
        foreignKeys = {
                @ForeignKey(entity = ClothingItem.class,
                        parentColumns = "id",
                        childColumns = "clothingItemId",
                        onDelete = ForeignKey.CASCADE)
        })
public class ClothingItemDateCrossRef {

    public int clothingItemId;  // Matches the type of ClothingItem.id
    public long date;           // Represents a timestamp

    // Constructeur avec les deux arguments
    public ClothingItemDateCrossRef(int clothingItemId, long date) {
        this.clothingItemId = clothingItemId;
        this.date = date;
    }
    // Getters et setters
    public int getClothingItemId() {
        return clothingItemId;
    }

    public void setClothingItemId(int clothingItemId) {
        this.clothingItemId = clothingItemId;
    }

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        this.date = date;
    }
}