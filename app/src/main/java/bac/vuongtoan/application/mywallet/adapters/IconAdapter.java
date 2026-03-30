package bac.vuongtoan.application.mywallet.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import bac.vuongtoan.application.mywallet.R;

public class IconAdapter extends RecyclerView.Adapter<IconAdapter.IconViewHolder> {

    private int[] iconResIds;
    private int selectedPosition = -1;
    private OnIconSelectedListener listener;

    public interface OnIconSelectedListener {
        void onIconSelected(int iconResId);
    }

    public IconAdapter(int[] iconResIds, OnIconSelectedListener listener) {
        this.iconResIds = iconResIds;
        this.listener = listener;
    }

    @NonNull
    @Override
    public IconViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_icon, parent, false);
        return new IconViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IconViewHolder holder, int position) {
        int iconResId = iconResIds[position];
        holder.ivIcon.setImageResource(iconResId);

        if (selectedPosition == position) {
            holder.ivIcon.setBackgroundColor(Color.parseColor("#B3D4FF")); // Highlight color
        } else {
            holder.ivIcon.setBackgroundColor(Color.parseColor("#E0E0E0")); // Default color
        }

        holder.itemView.setOnClickListener(v -> {
            int oldSelected = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(oldSelected);
            notifyItemChanged(selectedPosition);
            
            if (listener != null) {
                listener.onIconSelected(iconResId);
            }
        });
    }

    @Override
    public int getItemCount() {
        return iconResIds != null ? iconResIds.length : 0;
    }
    
    public int getSelectedIcon() {
        if (selectedPosition >= 0 && selectedPosition < iconResIds.length) {
            return iconResIds[selectedPosition];
        }
        return -1;
    }
    
    public void setSelectedIcon(int iconResId) {
        for (int i = 0; i < iconResIds.length; i++) {
            if (iconResIds[i] == iconResId) {
                int oldSelected = selectedPosition;
                selectedPosition = i;
                if (oldSelected != -1) notifyItemChanged(oldSelected);
                notifyItemChanged(selectedPosition);
                break;
            }
        }
    }

    static class IconViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;

        public IconViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivIcon);
        }
    }
}
