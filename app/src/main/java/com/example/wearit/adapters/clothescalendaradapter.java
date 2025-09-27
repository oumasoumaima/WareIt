package com.example.wearit.adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.wearit.R;
import com.example.wearit.activities.database.AppDatabase;
import com.example.wearit.models.ClothingItem;
import com.example.wearit.models.ClothingItemDateCrossRef;

import java.util.List;
import java.util.concurrent.Executors;

public class clothescalendaradapter extends ArrayAdapter<ClothingItem> {

    private Context context;
    private List<ClothingItem> clothingItems;

    public clothescalendaradapter(Context context, List<ClothingItem> items) {
        super(context, 0, items);
        this.context = context;
        this.clothingItems = items;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // Vérifie si une vue est réutilisée, sinon crée une nouvelle
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_layout, parent, false);
        }

        // Récupère l'élément de la liste à cette position
        ClothingItem currentItem = clothingItems.get(position);

        // Liaison des vues
        ImageView imageView = convertView.findViewById(R.id.item_image);
        TextView textView = convertView.findViewById(R.id.item_name);
        Button deleteButton = convertView.findViewById(R.id.delete_button2);

        // Remplir avec les données
        if (currentItem.getImage() != null && currentItem.getImage().length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(currentItem.getImage(), 0, currentItem.getImage().length);
            imageView.setImageBitmap(bitmap);
        } else {
            imageView.setImageResource(R.drawable.ic_default_image); // une image par défaut si image null
        }

        textView.setText(currentItem.getName());

        // Action pour supprimer (tu peux ajouter un listener si tu veux une action de suppression ici)
        deleteButton.setOnClickListener(v -> {
            ClothingItem item = getItem(position);

            if (item != null) {
                // Exécuter la requête de la base de données en arrière-plan
                Executors.newSingleThreadExecutor().execute(() -> {
                    // Récupère la date associée à l'élément via la jointure (dans un thread en arrière-plan)
                    long itemDate = getDateFromCrossRef(item.getId());

                    // Créer l'objet ClothingItemDateCrossRef avec les données nécessaires
                    ClothingItemDateCrossRef crossRef = new ClothingItemDateCrossRef(item.getId(), itemDate);

                    // Exécution en arrière-plan pour supprimer la relation
                    Executors.newSingleThreadExecutor().execute(() -> {
                        AppDatabase.getInstance(context)
                                .clothingItemWithDatesDao()
                                .deleteClothingDateCrossRef(crossRef);  // Supprimer la relation

                        // Mettre à jour l'UI dans le thread principal
                        new Handler(Looper.getMainLooper()).post(() -> {
                            clothingItems.remove(position);
                            notifyDataSetChanged();
                            Toast.makeText(context, "Relation supprimée pour : " + item.getName(), Toast.LENGTH_SHORT).show();
                        });
                    });
                });
            }
        });






        return convertView;
    }
    private long getDateFromCrossRef(int clothingItemId) {
        // Effectuer une requête pour obtenir la date de la jointure en utilisant l'ID de l'élément
        ClothingItemDateCrossRef crossRef = AppDatabase.getInstance(context)
                .clothingItemWithDatesDao()
                .getDateForClothingItem(clothingItemId);  // Implémenter la méthode dans DAO

        if (crossRef != null) {
            return crossRef.getDate();  // Retourne la date si trouvée
        } else {
            return -1;  // Valeur par défaut si aucune date n'est trouvée
        }
    }

}