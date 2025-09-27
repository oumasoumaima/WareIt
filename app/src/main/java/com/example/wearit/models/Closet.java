package com.example.wearit.models;

import android.content.ClipData;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Environment;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Query;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@Entity(tableName = "closets")
public class Closet implements Parcelable {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String coverImageUri; // Changed from byte[] to String URI
    private List<String> itemDescriptions;

    // Regular constructor for your app's use
    public Closet(String name, String coverImageUri) {
        this.name = name;
        this.coverImageUri = coverImageUri;
        this.itemDescriptions = new ArrayList<>();
    }

    // Constructor for Parcelable (used internally by Android)
    protected Closet(Parcel in) {
        id = in.readInt();
        name = in.readString();
        coverImageUri = in.readString();
        itemDescriptions = in.createStringArrayList();
    }

    // Creator for Parcelable
    public static final Creator<Closet> CREATOR = new Creator<Closet>() {
        @Override
        public Closet createFromParcel(Parcel in) {
            return new Closet(in); // This uses the Parcel constructor
        }

        @Override
        public Closet[] newArray(int size) {
            return new Closet[size];
        }
    };

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCoverImageUri() { return coverImageUri; }
    public void setCoverImageUri(String coverImageUri) { this.coverImageUri = coverImageUri; }
    public List<String> getItemDescriptions() { return itemDescriptions; }
    public void setItemDescriptions(List<String> itemDescriptions) {
        this.itemDescriptions = itemDescriptions != null ? itemDescriptions : new ArrayList<>();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(name);
        dest.writeString(coverImageUri);
        dest.writeStringList(itemDescriptions);
    }


}