package bac.vuongtoan.application.mywallet;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.List;

import bac.vuongtoan.application.mywallet.models.Category;
import bac.vuongtoan.application.mywallet.utils.CategoryManager;
import bac.vuongtoan.application.mywallet.adapters.CategorySpinnerAdapter;

public class AddTransactionActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private Spinner spinnerCategory;
    private EditText etAmount, etNote;
    private TextView tvTransactionDate;
    private MaterialButton btnSave, btnDelete;
    private MaterialToolbar toolbar;

    private Calendar calendar;
    private boolean isIncome = false; // default is Khoản chi
    private boolean isEditMode = false;
    private String editingTransactionId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_transaction);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.appBarAddTransaction), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        initViews();
        setupListeners();

        // Check for edit mode
        editingTransactionId = getIntent().getStringExtra("EXTRA_TRANSACTION_ID");
        if (editingTransactionId != null) {
            isEditMode = true;
            loadTransactionData(editingTransactionId);
        } else {
            setupSpinner(isIncome);
        }
    }

    private void initViews() {
        tabLayout = findViewById(R.id.tabLayoutTransactionType);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        etAmount = findViewById(R.id.etAmount);
        etNote = findViewById(R.id.etNote);
        tvTransactionDate = findViewById(R.id.tvTransactionDate);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
        toolbar = findViewById(R.id.toolbarAddTransaction);

        calendar = Calendar.getInstance();
        updateDateText();
    }

    private void setupListeners() {
        toolbar.setNavigationOnClickListener(v -> finish());

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                isIncome = (tab.getPosition() == 1);
                setupSpinner(isIncome);
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        findViewById(R.id.layoutDate).setOnClickListener(v -> showDatePicker());

        btnSave.setOnClickListener(v -> saveTransaction());
        
        btnDelete.setOnClickListener(v -> {
            if (isEditMode && editingTransactionId != null) {
                bac.vuongtoan.application.mywallet.utils.TransactionManager.getInstance().deleteTransaction(editingTransactionId);
                Toast.makeText(this, "Đã xóa giao dịch", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void loadTransactionData(String id) {
        bac.vuongtoan.application.mywallet.models.Transaction tx = bac.vuongtoan.application.mywallet.utils.TransactionManager.getInstance().getTransactionById(id);
        if (tx == null) {
            finish();
            return;
        }

        toolbar.setTitle("Sửa giao dịch");
        btnSave.setText("Cập nhật giao dịch");
        btnDelete.setVisibility(android.view.View.VISIBLE);

        etAmount.setText(String.valueOf(tx.getAmountValue()));
        etNote.setText(tx.getNote());
        tvTransactionDate.setText(tx.getTime());
        // SimpleDate parsing for calendar
        try {
            calendar.setTime(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(tx.getTime()));
        } catch (Exception e) {}

        isIncome = tx.isIncome();
        tabLayout.getTabAt(isIncome ? 1 : 0).select();
        setupSpinner(isIncome);

        // Try to select the right category in the spinner
        for (int i = 0; i < spinnerCategory.getCount(); i++) {
            Category cat = (Category) spinnerCategory.getItemAtPosition(i);
            if (cat.getName().equals(tx.getTitle())) {
                spinnerCategory.setSelection(i);
                break;
            }
        }
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateDateText();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void updateDateText() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        tvTransactionDate.setText(sdf.format(calendar.getTime()));
    }

    private void setupSpinner(boolean income) {
        List<Category> categories = CategoryManager.getInstance().getCategories(income);
        CategorySpinnerAdapter adapter = new CategorySpinnerAdapter(this, categories);
        spinnerCategory.setAdapter(adapter);
    }

    private void saveTransaction() {
        String amountStr = etAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số tiền", Toast.LENGTH_SHORT).show();
            return;
        }

        String category = spinnerCategory.getSelectedItem().toString();
        String note = etNote.getText().toString().trim();
        String date = tvTransactionDate.getText().toString();
        String type = isIncome ? "Thu" : "Chi";

        long amountVal = Long.parseLong(amountStr);

        if (isEditMode) {
            bac.vuongtoan.application.mywallet.models.Transaction tx = bac.vuongtoan.application.mywallet.utils.TransactionManager.getInstance().getTransactionById(editingTransactionId);
            if (tx != null) {
                tx.setAmountValue(amountVal);
                tx.setTitle(category);
                tx.setTime(date);
                tx.setIncome(isIncome);
                tx.setNote(note);
                bac.vuongtoan.application.mywallet.utils.TransactionManager.getInstance().updateTransaction(tx);
                Toast.makeText(this, "Đã cập nhật giao dịch", Toast.LENGTH_SHORT).show();
            }
        } else {
            bac.vuongtoan.application.mywallet.models.Transaction newTx = 
                new bac.vuongtoan.application.mywallet.models.Transaction(category, date, amountVal, isIncome, note);
            bac.vuongtoan.application.mywallet.utils.TransactionManager.getInstance().addTransaction(newTx);
            Toast.makeText(this, "Đã thêm giao dịch", Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}
