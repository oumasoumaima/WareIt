package com.example.wearit.adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.wearit.models.ClothingItem;
import com.example.wearit.R;

import java.util.List;

public class ItemGridAdapter extends BaseAdapter {

    private Context context;
    private List<ClothingItem> items;
    private LayoutInflater inflater;

    public ItemGridAdapter(Context context, List<ClothingItem> items) {
        this.context = context;
        this.items = items;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Object getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        // Inflate the layout if needed
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_layout, parent, false);
        }

        // Bind views
        ImageView itemImage = convertView.findViewById(R.id.item_image);
        TextView itemName = convertView.findViewById(R.id.item_name);
        Button deleteButton = convertView.findViewById(R.id.delete_button2);

        final ClothingItem item = items.get(position);

        // Set data
        itemName.setText(item.getName());

        // Check if the item has an image, and load it
        if (item.getImage() != null) {
            // Si l'image est en byte[]
            Bitmap bitmap = BitmapFactory.decodeByteArray(item.getImage(), 0, item.getImage().length);
            itemImage.setImageBitmap(bitmap);
        }

        // Handle delete button click (si nécessaire)

        deleteButton.setOnClickListener(v -> {
            items.remove(position);
            notifyDataSetChanged();
        });

        return convertView;
    }
}
