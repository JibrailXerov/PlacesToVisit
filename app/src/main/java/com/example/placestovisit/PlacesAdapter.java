package com.example.placestovisit;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.placestovisit.data.Place;

import java.util.List;

public class PlacesAdapter extends RecyclerView.Adapter<PlacesAdapter.PlaceViewHolder> {

    public interface OnItemActionListener {
        void onEdit(Place place, int position);
        void onShowOnMap(Place place, int position);
        void onDelete(Place place, int position);
        void onItemClick(Place place, int position);
    }

    private final Context context;
    private final List<Place> items;
    private final OnItemActionListener listener;

    public PlacesAdapter(Context context, List<Place> items, OnItemActionListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_list, parent, false);
        return new PlaceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void updateList(List<Place> newList) {
        items.clear();
        if (newList != null) items.addAll(newList);
        notifyDataSetChanged();
    }

    static class PlaceViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        ImageView btnEdit;
        ImageView btnMap;
        ImageView btnDelete;

        public PlaceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.itemTitle);
            btnEdit = itemView.findViewById(R.id.buttonEdit);
            btnMap = itemView.findViewById(R.id.buttonMap);
            btnDelete = itemView.findViewById(R.id.buttonDelete);
        }

        void bind(final Place place, final OnItemActionListener listener) {
            tvTitle.setText(place.name == null ? "Без имени" : place.name);

            btnEdit.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) listener.onEdit(place, pos);
            });
            //открываем активити карты с привязанной точкой
            btnMap.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) listener.onShowOnMap(place, pos);
            });
            //удаляем элемент
            btnDelete.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) listener.onDelete(place, pos);
            });

            itemView.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) listener.onItemClick(place, pos);
            });
        }
    }
}
