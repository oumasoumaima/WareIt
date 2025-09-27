package com.example.wearit.adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckedTextView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

import com.example.wearit.R;
import com.example.wearit.models.ClothingItem;

import java.util.List;

public class ClothingListAdapter extends ArrayAdapter<ClothingItem> {
    private final Context context;
    private final ListView listView;

    public ClothingListAdapter(Context context, List<ClothingItem> items, ListView listView) {
        super(context, 0, items);
        this.context = context;
        this.listView = listView;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = LayoutInflater.from(context).inflate(R.layout.item_selectable_clothing, parent, false);
        }

        ClothingItem item = getItem(position);
        CheckedTextView checkedTextView = row.findViewById(R.id.checkedTextView);
        ImageView imageView = row.findViewById(R.id.imageViewClothing);

        checkedTextView.setText(item.getName());
        // Gérer l'image de l'élément de vêtement
        if (item.getImage() != null && item.getImage().length > 0) {
            // Si l'image est présente, la convertir en Bitmap et l'afficher
            Bitmap bitmap = BitmapFactory.decodeByteArray(item.getImage(), 0, item.getImage().length);
            imageView.setImageBitmap(bitmap);
        } else {
            // Si l'image n'est pas présente, afficher une image par défaut
            imageView.setImageResource(R.drawable.ic_closet);
        }
        // Mise à jour de l'état de la checkbox
        checkedTextView.setChecked(listView.isItemChecked(position));

        // Debug toast
        checkedTextView.setOnClickListener(v -> {
            boolean newState = !listView.isItemChecked(position);
            listView.setItemChecked(position, newState);
            checkedTextView.setChecked(newState);
            Toast.makeText(context,
                    item.getName() + (newState ? " sélectionné" : " désélectionné"),
                    Toast.LENGTH_SHORT).show();
        });

        return row;
    }
}
