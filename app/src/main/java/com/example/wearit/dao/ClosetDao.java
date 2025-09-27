package com.example.wearit.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import com.example.wearit.models.Closet;
import com.example.wearit.models.ClosetClothingItem;
import com.example.wearit.models.ClosetWithItems;
import com.example.wearit.models.ClothingItem;

import java.util.List;

@Dao
public interface ClosetDao {


    @Insert long insert(Closet closet);

    @Query("SELECT * FROM closets")
    List<Closet> getAllClosets();

    @Query("SELECT * FROM closets WHERE name = :name LIMIT 1")
    Closet getClosetByName(String name);

    @Query("SELECT * FROM closets WHERE id = :closetId")
    Closet getClosetById(long closetId);
   /* @Insert
    void insertClosetClothingItem(ClosetClothingItem closetClothingItem);*/

    @Query("SELECT * FROM clothing_items " +
            "INNER JOIN closet_clothing_item ON clothing_items.id = closet_clothing_item.clothingItemId " +
            "WHERE closet_clothing_item.closetId = :closetId")
    LiveData<List<ClothingItem>> getClothingItemsForCloset(int closetId);

    @Transaction
    @Query("SELECT * FROM closets WHERE id = :closetId")
    LiveData<ClosetWithItems> getClosetWithItems(long closetId);

    @Query("SELECT * FROM closet_clothing_item WHERE closetId = :closetId")
    List<ClosetClothingItem> getClosetClothingItemsForCloset(int closetId);

    @Query("SELECT COUNT(*) FROM closet_clothing_item WHERE closetId = :closetId")
    int getClothingItemCountForCloset(int closetId);

    @Transaction
    @Query("SELECT * FROM closets WHERE id = :closetId")
    ClosetWithItems getClosetWithItemsSync(long closetId);

    // Méthode pour supprimer UNIQUEMENT la liaison (pas les items eux-mêmes)
    @Query("DELETE FROM closet_clothing_item WHERE closetId = :closetId AND clothingItemId = :itemId")
    void removeItemFromCloset(int closetId, int itemId);
    @Delete
    void deleteCloset(Closet closet);
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertClosetClothingItem(ClosetClothingItem item);

    @Query("SELECT COUNT(*) FROM closets")
    int getClosetCount();
}


