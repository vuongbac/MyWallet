package bac.vuongtoan.application.mywallet.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import bac.vuongtoan.application.mywallet.R;
import bac.vuongtoan.application.mywallet.adapters.TransactionAdapter;
import bac.vuongtoan.application.mywallet.models.Transaction;
import bac.vuongtoan.application.mywallet.utils.TransactionManager;

public class WalletFragment extends Fragment {

    private enum SortMode {
        NONE, AMOUNT_ASC, AMOUNT_DESC
    }

    private enum FilterMode {
        ALL, INCOME, EXPENSE
    }

    private TransactionAdapter adapter;
    private List<Transaction> allTransactions = new ArrayList<>();
    private SortMode currentSortMode = SortMode.NONE;
    private FilterMode currentFilterMode = FilterMode.ALL;
    
    // UI elements for sorting
    private TextView tvSortAmount;
    private TextView tvFilterType;
    private TextView tvTotalBalance;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wallet, container, false);
        
        setupViews(view);
        loadTransactions();
        
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTransactions();
    }

    private void loadTransactions() {
        allTransactions.clear();
        allTransactions.addAll(TransactionManager.getInstance().getTransactions());
        applySorting();
        updateCurrentMonthBalance();
    }

    private void setupViews(View view) {
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewTransactions);
        adapter = new TransactionAdapter();
        recyclerView.setAdapter(adapter);

        FloatingActionButton fabAdd = view.findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> {
            if (getActivity() != null) {
                android.content.Intent intent = new android.content.Intent(getActivity(), bac.vuongtoan.application.mywallet.AddTransactionActivity.class);
                startActivity(intent);
            }
        });

        // Cập nhật ngày tháng hiện tại
        TextView tvDate = view.findViewById(R.id.tvDate);
        String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        tvDate.setText(currentDate);

        // Sorting Actions
        tvSortAmount = view.findViewById(R.id.tvSortAmount);
        tvFilterType = view.findViewById(R.id.tvFilterType);
        tvTotalBalance = view.findViewById(R.id.tvTotalBalance);

        tvSortAmount.setOnClickListener(v -> {
            if (currentSortMode == SortMode.AMOUNT_DESC) {
                currentSortMode = SortMode.AMOUNT_ASC;
                tvSortAmount.setText("Giá ↑");
            } else {
                currentSortMode = SortMode.AMOUNT_DESC;
                tvSortAmount.setText("Giá ↓");
            }
            applySorting();
        });

        tvFilterType.setOnClickListener(v -> {
            if (currentFilterMode == FilterMode.ALL) {
                currentFilterMode = FilterMode.INCOME;
                tvFilterType.setText("Lọc: Khoản thu");
            } else if (currentFilterMode == FilterMode.INCOME) {
                currentFilterMode = FilterMode.EXPENSE;
                tvFilterType.setText("Lọc: Khoản chi");
            } else {
                currentFilterMode = FilterMode.ALL;
                tvFilterType.setText("Lọc: Tất cả");
            }
            applySorting();
        });
    }

    // Đã chuyển generateDemoData() vào TransactionManager

    private void updateCurrentMonthBalance() {
        if (tvTotalBalance == null) return;

        Calendar calendar = Calendar.getInstance();
        int currentMonth = calendar.get(Calendar.MONTH);
        int currentYear = calendar.get(Calendar.YEAR);

        long totalIncome = 0;
        long totalExpense = 0;

        for (Transaction tx : allTransactions) {
            Calendar txCalendar = Calendar.getInstance();
            txCalendar.setTime(tx.getDate());
            
            if (txCalendar.get(Calendar.MONTH) == currentMonth && txCalendar.get(Calendar.YEAR) == currentYear) {
                if (tx.isIncome()) {
                    totalIncome += tx.getAmountValue();
                } else {
                    totalExpense += tx.getAmountValue();
                }
            }
        }

        long balance = totalIncome - totalExpense;
        String formattedBalance = String.format(Locale.getDefault(), "%,d", balance).replace(',', '.') + " VND";
        tvTotalBalance.setText(formattedBalance);
    }

    private void applySorting() {
        List<Transaction> filteredList = new ArrayList<>();
        
        for (Transaction tx : allTransactions) {
            if (currentFilterMode == FilterMode.ALL) {
                filteredList.add(tx);
            } else if (currentFilterMode == FilterMode.INCOME && tx.isIncome()) {
                filteredList.add(tx);
            } else if (currentFilterMode == FilterMode.EXPENSE && !tx.isIncome()) {
                filteredList.add(tx);
            }
        }

        // Group by Date: Primary sort by Date, Secondary sort by Amount
        Collections.sort(filteredList, (t1, t2) -> {
            // Default Date Sort: Newest first (DESC)
            int dateCompare = t2.getDate().compareTo(t1.getDate());

            if (dateCompare != 0) {
                return dateCompare;
            }

            // Within the same date, sort by amount if chosen
            if (currentSortMode == SortMode.AMOUNT_ASC) {
                return Long.compare(t1.getAmountValue(), t2.getAmountValue());
            } else if (currentSortMode == SortMode.AMOUNT_DESC) {
                return Long.compare(t2.getAmountValue(), t1.getAmountValue());
            }

            return 0; // Default same-day ordering
        });

        List<Object> finalItems = new ArrayList<>();
        String currentDateStr = null;

        for (Transaction tx : filteredList) {
            String txDate = tx.getTime(); // 'dd/MM/yyyy'
            if (currentDateStr == null || !currentDateStr.equals(txDate)) {
                currentDateStr = txDate;
                finalItems.add(currentDateStr);
            }
            finalItems.add(tx);
        }

        adapter.submitList(finalItems);
    }
}
