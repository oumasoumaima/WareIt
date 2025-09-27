package com.example.wearit.models;

import androidx.room.ColumnInfo;
import androidx.room.Junction;
import androidx.room.Relation;

import java.util.List;

public class DateWithClothingItems {
    @ColumnInfo(name = "date")
    public long date;

    @Relation(
            parentColumn = "date",
            entityColumn = "id",
            associateBy = @Junction(ClothingItemDateCrossRef.class)
    )
    public List<ClothingItem> clothingItems;
}
