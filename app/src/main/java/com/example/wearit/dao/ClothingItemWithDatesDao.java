package com.example.wearit.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import com.example.wearit.models.ClothingItem;
import com.example.wearit.models.ClothingItemDateCrossRef;
import com.example.wearit.models.DateWithClothingItems;

import java.util.List;

@Dao
public interface ClothingItemWithDatesDao {
    // Insert single cross-ref
    @Insert
    void insertCrossRef(ClothingItemDateCrossRef crossRef);

    // Insert multiple cross-refs (add this)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertCrossRefs(List<ClothingItemDateCrossRef> crossRefs);


    // Add this query to get clothing items for a specific date
    @Transaction
    @Query("SELECT * FROM clothing_items " +
            "WHERE id IN (" +
            "    SELECT clothingItemId FROM clothingitemdatecrossref " +
            "    WHERE date = :date" +
            ")")
    LiveData<List<ClothingItem>> getClothingItemsForDate(long date);

    @Delete
    void deleteClothingDateCrossRef(ClothingItemDateCrossRef ref);

    @Query("SELECT * FROM ClothingItemDateCrossRef WHERE clothingItemId = :clothingItemId")
    ClothingItemDateCrossRef getDateForClothingItem(int clothingItemId);




}