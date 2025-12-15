package com.example.sustaina;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TipsAdapter extends RecyclerView.Adapter<TipsAdapter.TipViewHolder> {

    private List<EcoTip> tipsList;

    public TipsAdapter(List<EcoTip> tipsList) {
        this.tipsList = tipsList;
    }

    @NonNull
    @Override
    public TipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // This connects to the item_tip.xml layout
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tip, parent, false);
        return new TipViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TipViewHolder holder, int position) {
        EcoTip tip = tipsList.get(position);

        // Set the text from the API
        holder.tvTitle.setText(tip.getTitle());
        holder.tvDesc.setText(tip.getDescription());
        holder.tvCategory.setText(tip.getCategory()); // Displays the News Source name

        // --- SMART ICON LOGIC ---
        // We check the news title for keywords to pick the matching icon and color
        String titleLower = tip.getTitle().toLowerCase();

        if (titleLower.contains("water") || titleLower.contains("ocean") || titleLower.contains("river") || titleLower.contains("sea")) {
            // WATER THEME
            holder.imgIcon.setImageResource(R.drawable.ic_water_drop);
            holder.iconBg.setBackgroundTintList(ColorStateList.valueOf(0xFFE3F2FD)); // Light Blue
            holder.imgIcon.setColorFilter(0xFF2196F3); // Blue Icon

        } else if (titleLower.contains("energy") || titleLower.contains("solar") || titleLower.contains("electric") || titleLower.contains("power")) {
            // ENERGY THEME
            holder.imgIcon.setImageResource(R.drawable.ic_bolt);
            holder.iconBg.setBackgroundTintList(ColorStateList.valueOf(0xFFFFF8E1)); // Light Yellow
            holder.imgIcon.setColorFilter(0xFFFFC107); // Yellow Icon

        } else if (titleLower.contains("food") || titleLower.contains("diet") || titleLower.contains("farm") || titleLower.contains("eat")) {
            // FOOD THEME
            holder.imgIcon.setImageResource(R.drawable.ic_add);
            holder.iconBg.setBackgroundTintList(ColorStateList.valueOf(0xFFFFF3E0)); // Light Orange
            holder.imgIcon.setColorFilter(0xFFFF9800); // Orange Icon

        } else {
            // DEFAULT NATURE THEME (Leaf)
            holder.imgIcon.setImageResource(R.drawable.ic_leaf);
            holder.iconBg.setBackgroundTintList(ColorStateList.valueOf(0xFFE8F5E9)); // Light Green
            holder.imgIcon.setColorFilter(0xFF4CAF50); // Green Icon
        }

        // --- CLICK LISTENER TO OPEN URL ---
        holder.itemView.setOnClickListener(v -> {
            // Check if URL exists to avoid crash
            if (tip.getUrl() != null && !tip.getUrl().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(tip.getUrl()));
                holder.itemView.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return tipsList.size();
    }

    // This class finds the views inside your item_tip.xml file
    public static class TipViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvCategory;
        ImageView imgIcon;
        View iconBg;

        public TipViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDesc = itemView.findViewById(R.id.tvDescription);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            imgIcon = itemView.findViewById(R.id.imgIcon);
            iconBg = itemView.findViewById(R.id.iconBg);
        }
    }
}