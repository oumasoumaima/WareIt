package com.example.wearit.models;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;

import java.util.List;

public class ClothingItemWithDates {
    @Embedded
    public ClothingItem clothingItem;

    @Relation(
            parentColumn = "id",
            entityColumn = "date",
            associateBy = @Junction(ClothingItemDateCrossRef.class)
    )
    public List<Long> dates; // Liste de dates (timestamps)
}
