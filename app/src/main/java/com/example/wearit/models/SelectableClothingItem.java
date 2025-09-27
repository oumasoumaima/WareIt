package com.example.wearit.models;

public class SelectableClothingItem {
    private ClothingItem item;
    private boolean isSelected;

    public SelectableClothingItem(ClothingItem item) {
        this.item = item;
        this.isSelected = false;
    }

    public ClothingItem getItem() {
        return item;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}
