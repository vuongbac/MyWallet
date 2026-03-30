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
import com.google.android.material.tabs.TabLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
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
        NONE, AMOUNT_ASC, AMOUNT_DESC, DATE_ASC, DATE_DESC
    }

    private TransactionAdapter adapter;
    private List<Transaction> allTransactions = new ArrayList<>();
    private SortMode currentSortMode = SortMode.NONE;
    
    // UI elements for sorting
    private TabLayout tabLayout;
    private TextView tvSortAmount;
    private TextView tvSortDate;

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
        if (tabLayout != null) {
            filterDataForTab(tabLayout.getSelectedTabPosition());
        }
    }

    private void setupViews(View view) {
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewTransactions);
        adapter = new TransactionAdapter();
        recyclerView.setAdapter(adapter);

        tabLayout = view.findViewById(R.id.tabLayout);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filterDataForTab(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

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
        tvSortDate = view.findViewById(R.id.tvSortDate);

        tvSortAmount.setOnClickListener(v -> {
            if (currentSortMode == SortMode.AMOUNT_DESC) {
                currentSortMode = SortMode.AMOUNT_ASC;
                tvSortAmount.setText("Giá ↑");
            } else {
                currentSortMode = SortMode.AMOUNT_DESC;
                tvSortAmount.setText("Giá ↓");
            }
            tvSortDate.setText("Ngày ↕"); // Reset nút ngày
            filterDataForTab(tabLayout.getSelectedTabPosition());
        });

        tvSortDate.setOnClickListener(v -> {
            if (currentSortMode == SortMode.DATE_DESC) {
                currentSortMode = SortMode.DATE_ASC;
                tvSortDate.setText("Ngày ↑"); 
            } else {
                currentSortMode = SortMode.DATE_DESC;
                tvSortDate.setText("Ngày ↓"); 
            }
            tvSortAmount.setText("Giá ↕"); // Reset nút giá
            filterDataForTab(tabLayout.getSelectedTabPosition());
        });
    }

    // Đã chuyển generateDemoData() vào TransactionManager

    private void filterDataForTab(int tabPosition) {
        if (tabLayout == null) return;
        
        boolean showIncome = (tabPosition == 0); // 0: Thu, 1: Chi
        List<Transaction> filteredList = new ArrayList<>();
        
        for (Transaction tx : allTransactions) {
            if (tx.isIncome() == showIncome) {
                filteredList.add(tx);
            }
        }

        // Apply logic sort
        Collections.sort(filteredList, (t1, t2) -> {
            switch (currentSortMode) {
                case AMOUNT_ASC:
                    return Long.compare(t1.getAmountValue(), t2.getAmountValue());
                case AMOUNT_DESC:
                    return Long.compare(t2.getAmountValue(), t1.getAmountValue());
                case DATE_ASC:
                    return t1.getDate().compareTo(t2.getDate());
                case DATE_DESC:
                    return t2.getDate().compareTo(t1.getDate());
                default:
                    return 0; // NONE
            }
        });
        
        adapter.submitList(filteredList);
    }
}
