package com.example.wearit.utils;  // Adaptez le package selon votre structure

import androidx.room.TypeConverter;
import java.util.Arrays;
import java.util.List;

public class Converters {

    // Convertit une String (stockée en DB) en List<String>
    @TypeConverter
    public static List<String> fromString(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        return Arrays.asList(value.split("\\|"));  // Séparateur "|"
    }

    // Convertit une List<String> en String (pour stockage en DB)
    @TypeConverter
    public static String toString(List<String> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        return String.join("|", list);  // Joint avec "|"
    }
}