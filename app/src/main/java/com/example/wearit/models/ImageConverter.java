package com.example.wearit.models;

import androidx.room.TypeConverter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ImageConverter {

    @TypeConverter
    public static byte[] fromString(String value) {
        if (value == null) {
            return null;
        }
        return value.getBytes();
    }

    @TypeConverter
    public static String toString(byte[] value) {
        if (value == null) {
            return null;
        }
        return new String(value);
    }
}
