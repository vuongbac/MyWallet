package bac.vuongtoan.application.mywallet.fragments;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import bac.vuongtoan.application.mywallet.R;
import bac.vuongtoan.application.mywallet.views.DonutChartView;

public class StatisticsFragment extends Fragment {

    private DonutChartView chartIncome;
    private DonutChartView chartExpense;
    private LinearLayout llLegendIncome;
    private LinearLayout llLegendExpense;

    private TextView tvTimePeriod;
    private TextView tvBalance;
    private TextView tvTotalIncome;
    private TextView tvTotalExpense;

    private Calendar currentCalendar;
    private boolean isMonthMode = true; // true: Theo tháng, false: Theo năm

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_statistics, container, false);
        
        currentCalendar = Calendar.getInstance();

        initViews(view);
        setupListeners(view);
        
        loadData();
        
        return view;
    }

    private void initViews(View view) {
        chartIncome = view.findViewById(R.id.chartIncome);
        chartExpense = view.findViewById(R.id.chartExpense);
        llLegendIncome = view.findViewById(R.id.llLegendIncome);
        llLegendExpense = view.findViewById(R.id.llLegendExpense);

        tvTimePeriod = view.findViewById(R.id.tvTimePeriod);
        tvBalance = view.findViewById(R.id.tvBalance);
        tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        tvTotalExpense = view.findViewById(R.id.tvTotalExpense);
    }
    
    private void setupListeners(View view) {
        TabLayout tabLayoutFilter = view.findViewById(R.id.tabLayoutFilter);
        tabLayoutFilter.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                isMonthMode = (tab.getPosition() == 0);
                currentCalendar = Calendar.getInstance(); 
                loadData();
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        ImageView btnPrev = view.findViewById(R.id.btnPrev);
        ImageView btnNext = view.findViewById(R.id.btnNext);

        btnPrev.setOnClickListener(v -> {
            if (isMonthMode) {
                currentCalendar.add(Calendar.MONTH, -1);
            } else {
                currentCalendar.add(Calendar.YEAR, -1);
            }
            loadData();
        });

        btnNext.setOnClickListener(v -> {
            if (isMonthMode) {
                currentCalendar.add(Calendar.MONTH, 1);
            } else {
                currentCalendar.add(Calendar.YEAR, 1);
            }
            loadData();
        });

        tvTimePeriod.setOnClickListener(v -> showMonthYearPicker());
    }

    private void showMonthYearPicker() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(getContext());
        builder.setTitle(isMonthMode ? "Chọn thời gian" : "Chọn năm");

        android.widget.LinearLayout layout = new android.widget.LinearLayout(getContext());
        layout.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        layout.setGravity(android.view.Gravity.CENTER);
        layout.setPadding(30, 30, 30, 30);

        final android.widget.NumberPicker monthPicker = new android.widget.NumberPicker(getContext());
        if (isMonthMode) {
            monthPicker.setMinValue(1);
            monthPicker.setMaxValue(12);
            monthPicker.setValue(currentCalendar.get(Calendar.MONTH) + 1);
            layout.addView(monthPicker);

            View space = new View(getContext());
            space.setLayoutParams(new android.widget.LinearLayout.LayoutParams(50, 0));
            layout.addView(space);
        }

        final android.widget.NumberPicker yearPicker = new android.widget.NumberPicker(getContext());
        yearPicker.setMinValue(2000);
        yearPicker.setMaxValue(2050);
        yearPicker.setValue(currentCalendar.get(Calendar.YEAR));
        layout.addView(yearPicker);

        builder.setView(layout);

        builder.setPositiveButton("Chọn", (dialog, which) -> {
            if (isMonthMode) {
                currentCalendar.set(Calendar.MONTH, monthPicker.getValue() - 1);
            }
            currentCalendar.set(Calendar.YEAR, yearPicker.getValue());
            loadData();
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void updateTimeText() {
        int year = currentCalendar.get(Calendar.YEAR);
        if (isMonthMode) {
            int month = currentCalendar.get(Calendar.MONTH) + 1;
            tvTimePeriod.setText(String.format(Locale.getDefault(), "Tháng %02d/%04d", month, year));
        } else {
            tvTimePeriod.setText(String.format(Locale.getDefault(), "Năm %04d", year));
        }
    }

    private void loadData() {
        updateTimeText();

        List<DonutChartView.PieSlice> incomeSlices = new ArrayList<>();
        List<DonutChartView.PieSlice> expenseSlices = new ArrayList<>();
        
        long totalIncome = 0;
        long totalExpense = 0;

        int targetYear = currentCalendar.get(Calendar.YEAR);
        int targetMonth = currentCalendar.get(Calendar.MONTH);

        List<bac.vuongtoan.application.mywallet.models.Transaction> transactions = bac.vuongtoan.application.mywallet.utils.TransactionManager.getInstance().getTransactions();

        java.util.Map<String, Long> incomeMap = new java.util.HashMap<>();
        java.util.Map<String, Long> expenseMap = new java.util.HashMap<>();

        for (bac.vuongtoan.application.mywallet.models.Transaction tx : transactions) {
            java.util.Date date = tx.getDate();
            Calendar txCal = Calendar.getInstance();
            txCal.setTime(date);

            int txYear = txCal.get(Calendar.YEAR);
            int txMonth = txCal.get(Calendar.MONTH);

            boolean match = false;
            if (isMonthMode) {
                match = (txYear == targetYear && txMonth == targetMonth);
            } else {
                match = (txYear == targetYear);
            }

            if (match) {
                if (tx.isIncome()) {
                    totalIncome += tx.getAmountValue();
                    incomeMap.put(tx.getTitle(), incomeMap.getOrDefault(tx.getTitle(), 0L) + tx.getAmountValue());
                } else {
                    totalExpense += tx.getAmountValue();
                    expenseMap.put(tx.getTitle(), expenseMap.getOrDefault(tx.getTitle(), 0L) + tx.getAmountValue());
                }
            }
        }

        String[] incomeColors = {"#4CAF50", "#8BC34A", "#CDDC39", "#009688", "#03A9F4"};
        int iColor = 0;
        for (java.util.Map.Entry<String, Long> entry : incomeMap.entrySet()) {
            incomeSlices.add(new DonutChartView.PieSlice(entry.getKey(), entry.getValue(), Color.parseColor(incomeColors[iColor % incomeColors.length])));
            iColor++;
        }

        String[] expenseColors = {"#F44336", "#FF9800", "#FFC107", "#E91E63", "#9C27B0"};
        int eColor = 0;
        for (java.util.Map.Entry<String, Long> entry : expenseMap.entrySet()) {
            expenseSlices.add(new DonutChartView.PieSlice(entry.getKey(), entry.getValue(), Color.parseColor(expenseColors[eColor % expenseColors.length])));
            eColor++;
        }

        // Cập nhật tổng quan Card
        long balance = totalIncome - totalExpense;
        tvTotalIncome.setText(formatMoney(totalIncome));
        tvTotalExpense.setText(formatMoney(totalExpense));
        tvBalance.setText(formatMoney(balance));

        // Cập nhật biểu đồ
        chartIncome.setSlices(incomeSlices);
        chartExpense.setSlices(expenseSlices);

        // Cập nhật Legend dọc
        buildLegend(llLegendIncome, incomeSlices);
        buildLegend(llLegendExpense, expenseSlices);
    }
    
    private String formatMoney(long amount) {
        String sign = amount < 0 ? "- " : "";
        return sign + String.format(Locale.getDefault(), "%,d", Math.abs(amount)).replace(',', '.') + " VND";
    }

    private void buildLegend(LinearLayout container, List<DonutChartView.PieSlice> slices) {
        container.removeAllViews();
        float total = 0;
        for (DonutChartView.PieSlice s : slices) total += s.value;
        
        for (DonutChartView.PieSlice slice : slices) {
            LinearLayout row = new LinearLayout(getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 12, 0, 12);
            
            View colorBox = new View(getContext());
            colorBox.setBackgroundColor(slice.color);
            LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(dpToPx(12), dpToPx(12));
            boxParams.setMargins(0, dpToPx(4), dpToPx(12), 0);
            colorBox.setLayoutParams(boxParams);
            
            TextView tvName = new TextView(getContext());
            tvName.setText(slice.name);
            tvName.setTextColor(Color.parseColor("#555555"));
            tvName.setTextSize(14f);
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            tvName.setLayoutParams(textParams);
            
            TextView tvPercent = new TextView(getContext());
            float percent = (total > 0) ? (slice.value / total * 100) : 0;
            tvPercent.setText(String.format(Locale.getDefault(), "%.1f%%", percent));
            tvPercent.setTextColor(Color.parseColor("#222222"));
            tvPercent.setTextSize(14f);
            tvPercent.setTypeface(null, Typeface.BOLD);
            
            row.addView(colorBox);
            row.addView(tvName);
            row.addView(tvPercent);
            
            container.addView(row);
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }
}
