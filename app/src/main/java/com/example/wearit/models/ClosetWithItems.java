package com.example.wearit.models;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;

import java.util.List;

public class ClosetWithItems {
    @Embedded
    public Closet closet;

    @Relation(
            parentColumn = "id",
            entityColumn = "id",
            associateBy = @Junction(
                    value = ClosetClothingItem.class,
                    parentColumn = "closetId",
                    entityColumn = "clothingItemId"
            )
    )
    public List<ClothingItem> items;
}