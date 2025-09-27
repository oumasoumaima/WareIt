package com.example.wearit.activities.database;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.wearit.dao.ClosetDao;
import com.example.wearit.dao.ClothingItemDao;
import com.example.wearit.dao.ClothingItemWithDatesDao;
import com.example.wearit.models.Closet;
import com.example.wearit.models.ClosetClothingItem;
import com.example.wearit.models.ClothingItem;
import com.example.wearit.models.ClothingItemDateCrossRef;
import com.example.wearit.models.ImageConverter;
import com.example.wearit.utils.Converters;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Closet.class, ClothingItem.class, ClosetClothingItem.class, ClothingItemDateCrossRef.class} ,version = 7)
@TypeConverters({Converters.class, ImageConverter.class})
public abstract class AppDatabase extends RoomDatabase {
    private static Context appContext;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(4);
    private static AppDatabase instance;

    public abstract ClothingItemDao clothingItemDao();
    public abstract ClosetDao closetDao();
    public abstract ClothingItemWithDatesDao clothingItemWithDatesDao();


    public static synchronized AppDatabase getInstance(Context context) {
        appContext = context.getApplicationContext();

        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "wardrobe_db")
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5,MIGRATION_5_7)
                    .addCallback(new RoomDatabase.Callback() {
                        @Override
                        public void onCreate(@NonNull SupportSQLiteDatabase db) {
                            super.onCreate(db);
                        }

                        @Override
                        public void onOpen(@NonNull SupportSQLiteDatabase db) {
                            super.onOpen(db);
                        }
                    })
                    .build();
        }
        return instance;
    }

    // Migration de la version 2 à 3
    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `closets` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT, `coverImage` BLOB)");
        }
    };

    // Migration de la version 3 à 4
    static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE clothing_items ADD COLUMN isSelected INTEGER DEFAULT 0 NOT NULL");
        }
    };

    // Migration de la version 4 à 5
    static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE closets ADD COLUMN item_descriptions TEXT");
        }
    };
    static final Migration MIGRATION_5_7 = new Migration(5, 7) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("DROP TABLE IF EXISTS `ClothingItemDateCrossRef`");
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `ClothingItemDateCrossRef` (" +
                            "`clothingItemId` INTEGER NOT NULL, " +
                            "`date` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`clothingItemId`, `date`), " +
                            "FOREIGN KEY(`clothingItemId`) REFERENCES `clothing_items`(`id`) ON DELETE CASCADE " +
                            ")"
            );
        }
    };


}
