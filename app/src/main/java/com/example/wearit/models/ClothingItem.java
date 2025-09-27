package com.example.wearit.models;

import android.graphics.BitmapFactory;
import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

@Entity(tableName = "clothing_items")
public class ClothingItem implements Parcelable {

    @PrimaryKey(autoGenerate = true)  // autoGenerate for an auto-incrementing primary key
    private int id;  // Unique ID for each clothing item

    private String name;
    private String season;  // New field for the season (e.g., Winter, Summer)
    private String color;   // New field for the color (e.g., #FF5733 for a color code)
    private String occasion; // New field for the occasion (e.g., Work, Casual, Date)
    private boolean isSelected;  // Nouveau champ ajouté
    @TypeConverters(ImageConverter.class)  // Add TypeConverter annotation for image
    private byte[] image;  // Store image as a byte array

    private int timesWorn;  // Number of times worn
    private long dateAdded; // Date added (timestamp)
    private String category; // Category of the clothing item (e.g., Shirt, Pants)

    // No-argument constructor is required by Room
    public ClothingItem() {
    }

    // Constructor with parameters
    public ClothingItem(String name, String season, String color, String occasion, byte[] image, int timesWorn, long dateAdded, String category) {
        this.name = name;
        this.season = season;
        this.color = color;
        this.occasion = occasion;
        this.image = image;
        this.timesWorn = timesWorn;
        this.dateAdded = dateAdded;
        this.category = category;
    }
    protected ClothingItem(Parcel in) {
        name = in.readString();
        isSelected = in.readByte() != 0;
    }
    public static final Parcelable.Creator<ClothingItem> CREATOR = new Creator<ClothingItem>() {
        @Override
        public ClothingItem createFromParcel(Parcel in) {
            return new ClothingItem(in);
        }

        @Override
        public ClothingItem[] newArray(int size) {
            return new ClothingItem[size];
        }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(name);
        dest.writeByte((byte) (isSelected ? 1 : 0));
    }

    @Override
    public int describeContents() {
        return 0;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getOccasion() { return occasion; }
    public void setOccasion(String occasion) { this.occasion = occasion; }

    public byte[] getImage() { return image; }
    public void setImage(byte[] image) { this.image = image; }

    public int getTimesWorn() { return timesWorn; }
    public void setTimesWorn(int timesWorn) { this.timesWorn = timesWorn; }

    public long getDateAdded() { return dateAdded; }
    public void setDateAdded(long dateAdded) { this.dateAdded = dateAdded; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    // Getter et Setter pour isSelected
    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean isSelected) {
        this.isSelected = isSelected;
    }

}
