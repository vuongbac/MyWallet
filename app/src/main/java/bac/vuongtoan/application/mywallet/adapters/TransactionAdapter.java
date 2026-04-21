package bac.vuongtoan.application.mywallet.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import bac.vuongtoan.application.mywallet.R;
import bac.vuongtoan.application.mywallet.models.Transaction;
import bac.vuongtoan.application.mywallet.models.Category;
import bac.vuongtoan.application.mywallet.utils.CategoryManager;

public class TransactionAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    private List<Object> items = new ArrayList<>();

    public void submitList(List<Object> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        if (items.get(position) instanceof String) {
            return TYPE_HEADER;
        }
        return TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_section_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
            return new TransactionViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder.getItemViewType() == TYPE_HEADER) {
            String dateHeader = (String) items.get(position);
            ((HeaderViewHolder) holder).tvHeaderDate.setText(dateHeader);
        } else {
            Transaction tx = (Transaction) items.get(position);
            TransactionViewHolder itemHolder = (TransactionViewHolder) holder;
            itemHolder.tvType.setText(tx.getTitle());
            itemHolder.tvTime.setText(tx.getTime());
            itemHolder.tvAmount.setText(tx.getDisplayAmount());

            Category cat = CategoryManager.getInstance().getCategoryByName(tx.getTitle());
            int iconResId = (cat != null) ? cat.getIconResId() : (tx.isIncome() ? R.drawable.ic_income : R.drawable.ic_outgoing);

            if (tx.isIncome()) {
                itemHolder.tvAmount.setTextColor(Color.parseColor("#4CAF50")); // Màu Xanh
                itemHolder.imgIcon.setImageResource(iconResId);
                itemHolder.imgIcon.clearColorFilter();
            } else {
                itemHolder.tvAmount.setTextColor(Color.parseColor("#F44336")); // Màu Đỏ
                itemHolder.imgIcon.setImageResource(iconResId);
                itemHolder.imgIcon.clearColorFilter();
            }

            itemHolder.itemView.setOnClickListener(v -> {
                android.content.Context context = itemHolder.itemView.getContext();
                android.content.Intent intent = new android.content.Intent(context, bac.vuongtoan.application.mywallet.AddTransactionActivity.class);
                intent.putExtra("EXTRA_TRANSACTION_ID", tx.getId());
                context.startActivity(intent);
            });
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvTime, tvAmount;
        ImageView imgIcon;

        TransactionViewHolder(View view) {
            super(view);
            tvType = view.findViewById(R.id.tvTransactionType);
            tvTime = view.findViewById(R.id.tvTransactionTime);
            tvAmount = view.findViewById(R.id.tvTransactionAmount);
            imgIcon = view.findViewById(R.id.imgIcon);
        }
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvHeaderDate;

        HeaderViewHolder(View view) {
            super(view);
            tvHeaderDate = view.findViewById(R.id.tvHeaderDate);
        }
    }
}
