package com.example.mymroject;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PlaceAdapter extends RecyclerView.Adapter<PlaceAdapter.PlaceViewHolder> {

    private final List<TouristPlace> places;
    private final OnPlaceClickListener editListener;
    private final OnPlaceClickListener deleteListener;

    // Interface for click listeners
    public interface OnPlaceClickListener {
        void onClick(TouristPlace place);
    }

    public PlaceAdapter(List<TouristPlace> places,
                        OnPlaceClickListener editListener,
                        OnPlaceClickListener deleteListener) {
        this.places = places;
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_place_admin, parent, false);
        return new PlaceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        TouristPlace place = places.get(position);

        holder.tvName.setText(place.getName());
        holder.tvType.setText(place.getType());

        // 🟢 عرض الصورة سواء كانت من الموارد (drawable) أو من المعرض (URI)
        String imageUri = place.getLargeImageUri();
        String iconUri = place.getSmallIconUri();

        if (imageUri != null && !imageUri.isEmpty()) {
            try {
                int resId = Integer.parseInt(imageUri);
                holder.ivImage.setImageResource(resId);
            } catch (NumberFormatException e) {
                try {
                    holder.ivImage.setImageURI(Uri.parse(imageUri));
                } catch (Exception ex) {
                    holder.ivImage.setImageResource(R.drawable.ic_launcher_foreground);
                }
            }
        }
        else if (iconUri != null && !iconUri.isEmpty()) {
            try {
                int resId = Integer.parseInt(iconUri);
                holder.ivImage.setImageResource(resId);
            } catch (NumberFormatException e) {
                try {
                    holder.ivImage.setImageURI(Uri.parse(iconUri));
                } catch (Exception ex) {
                    holder.ivImage.setImageResource(R.drawable.ic_launcher_foreground);
                }
            }
        }
        else {
            holder.ivImage.setImageResource(R.drawable.ic_launcher_foreground);
        }

        holder.btnEdit.setOnClickListener(v -> editListener.onClick(place));
        holder.btnDelete.setOnClickListener(v -> deleteListener.onClick(place));
    }
    @Override
    public int getItemCount() {
        return places.size();
    }

    // ViewHolder
    public static class PlaceViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvType;
        ImageButton btnEdit, btnDelete;

        public PlaceViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_place_image);
            tvName = itemView.findViewById(R.id.tv_place_name);
            tvType = itemView.findViewById(R.id.tv_place_type);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}
