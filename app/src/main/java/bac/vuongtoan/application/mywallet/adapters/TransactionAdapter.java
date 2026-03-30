package bac.vuongtoan.application.mywallet.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import bac.vuongtoan.application.mywallet.R;
import bac.vuongtoan.application.mywallet.models.Transaction;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private List<Transaction> transactions = new ArrayList<>();

    public void submitList(List<Transaction> newTransactions) {
        this.transactions.clear();
        if (newTransactions != null) {
            this.transactions.addAll(newTransactions);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction tx = transactions.get(position);
        holder.tvType.setText(tx.getTitle());
        holder.tvTime.setText(tx.getTime());
        holder.tvAmount.setText(tx.getDisplayAmount());

        if (tx.isIncome()) {
            holder.tvAmount.setTextColor(Color.parseColor("#4CAF50")); // Màu Xanh
        } else {
            holder.tvAmount.setTextColor(Color.parseColor("#F44336")); // Màu Đỏ
        }

        holder.itemView.setOnClickListener(v -> {
            android.content.Context context = holder.itemView.getContext();
            android.content.Intent intent = new android.content.Intent(context, bac.vuongtoan.application.mywallet.AddTransactionActivity.class);
            intent.putExtra("EXTRA_TRANSACTION_ID", tx.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvTime, tvAmount;

        ViewHolder(View view) {
            super(view);
            tvType = view.findViewById(R.id.tvTransactionType);
            tvTime = view.findViewById(R.id.tvTransactionTime);
            tvAmount = view.findViewById(R.id.tvTransactionAmount);
        }
    }
}
