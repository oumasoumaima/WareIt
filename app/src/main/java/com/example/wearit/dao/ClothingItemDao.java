package com.example.wearit.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.wearit.models.ClothingItem;

import java.util.List;

@Dao
public interface ClothingItemDao {
    @Insert
    void insert(ClothingItem clothingItem);

    @Delete
    void delete(ClothingItem clothingItem);

    @Update
    void update(ClothingItem clothingItem);

    @Query("SELECT * FROM clothing_items")
    LiveData<List<ClothingItem>> getAllClothingItems();
    // Add this synchronous version (for direct access)
    @Query("SELECT * FROM clothing_items")
    List<ClothingItem> getAllClothingItemsSync();
    @Query("SELECT * FROM clothing_items WHERE id = :id")
    ClothingItem getClothingItemById(int id);

    @Query("SELECT * FROM clothing_items WHERE id = :id LIMIT 1")
    ClothingItem getItemById(long id);

    @Query("SELECT COUNT(*) FROM clothing_items")
    int getClothingItemCount();


    @Query("SELECT * FROM clothing_items")
    List<ClothingItem> getAll();

}
