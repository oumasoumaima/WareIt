package com.example.wearit.activities;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import com.example.wearit.activities.database.AppDatabase;
import com.example.wearit.dao.ClosetDao;
import com.example.wearit.models.ClosetClothingItem;
import com.example.wearit.models.ClosetWithItems;
import com.example.wearit.models.ClothingItem;
import com.example.wearit.dao.ClothingItemDao;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ClosetViewModel extends AndroidViewModel {
    private final ClothingItemDao clothingItemDao;
    private final ClosetDao closetDao;
    private final MutableLiveData<List<ClothingItem>> clothingItems = new MutableLiveData<>();
    private LiveData<ClosetWithItems> closetWithItems;
    public ClosetViewModel(Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        clothingItemDao = database.clothingItemDao();
        closetDao = database.closetDao();

        clothingItemDao.getAllClothingItems().observeForever(new Observer<List<ClothingItem>>() {
            @Override
            public void onChanged(List<ClothingItem> clothingItemList) {
                clothingItems.setValue(clothingItemList);
            }
        });
    }

    public LiveData<List<ClothingItem>> getClothingItemsForCloset(int closetId) {
        return closetDao.getClothingItemsForCloset(closetId);
    }

    public void addItemsToCloset(int closetId, List<ClothingItem> items) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            for (ClothingItem item : items) {
                closetDao.insertClosetClothingItem(new ClosetClothingItem(closetId, item.getId()));
            }
        });
    }

    public LiveData<List<ClothingItem>> getClothingItems() {
        return clothingItems;
    }
    public LiveData<ClosetWithItems> getClosetWithItems(long closetId) {
        return closetDao.getClosetWithItems(closetId);
    }
    public void sortByRecentlyAdded() {
        List<ClothingItem> currentItems = clothingItems.getValue();
        if (currentItems != null) {
            Collections.sort(currentItems, (item1, item2) -> Long.compare(item2.getDateAdded(), item1.getDateAdded()));
            clothingItems.setValue(currentItems);
        }
    }

    public void sortByRecentlyWorn() {
        List<ClothingItem> currentItems = clothingItems.getValue();
        if (currentItems != null) {
            Collections.sort(currentItems, (item1, item2) -> Long.compare(item2.getDateAdded(), item1.getDateAdded()));
            clothingItems.setValue(currentItems);
        }
    }

    public void sortByLeastWorn() {
        List<ClothingItem> currentItems = clothingItems.getValue();
        if (currentItems != null) {
            Collections.sort(currentItems, Comparator.comparingInt(ClothingItem::getTimesWorn));
            clothingItems.setValue(currentItems);
        }
    }

    public void sortByMostWorn() {
        List<ClothingItem> currentItems = clothingItems.getValue();
        if (currentItems != null) {
            Collections.sort(currentItems, (item1, item2) -> Integer.compare(item2.getTimesWorn(), item1.getTimesWorn()));
            clothingItems.setValue(currentItems);
        }
    }

    public void sortByCategory() {
        List<ClothingItem> currentItems = clothingItems.getValue();
        if (currentItems != null) {
            Collections.sort(currentItems, Comparator.comparing(ClothingItem::getCategory));
            clothingItems.setValue(currentItems);
        }
    }

    public void deleteClothingItem(ClothingItem item) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            clothingItemDao.delete(item);
        });
    }
    public void refreshClosetWithItems(long closetId) {
        closetWithItems = closetDao.getClosetWithItems(closetId);
    }
}