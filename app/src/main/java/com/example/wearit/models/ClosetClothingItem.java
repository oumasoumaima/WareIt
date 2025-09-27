package com.example.wearit.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

import com.example.wearit.models.Closet;
import com.example.wearit.models.ClothingItem;

@Entity(
        tableName = "closet_clothing_item",
        primaryKeys = {"closetId", "clothingItemId"},
        foreignKeys = {
                @ForeignKey(entity = Closet.class,
                        parentColumns = "id",
                        childColumns = "closetId",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = ClothingItem.class,
                        parentColumns = "id",
                        childColumns = "clothingItemId",
                        onDelete = ForeignKey.CASCADE)
        }
)
public class ClosetClothingItem {
    public int closetId;
    public int clothingItemId;

    public ClosetClothingItem(int closetId, int clothingItemId) {
        this.closetId = closetId;
        this.clothingItemId = clothingItemId;
    }
    public void setClosetId(int closetId) {
        this.closetId = closetId;
    }

    public void setClothingItemId(int clothingItemId) {
        this.clothingItemId = clothingItemId;
    }

    // Optional: You can also add getters if needed
    public int getClosetId() {
        return closetId;
    }

    public int getClothingItemId() {
        return clothingItemId;
    }
}
