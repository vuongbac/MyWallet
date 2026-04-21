package bac.vuongtoan.application.mywallet;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;

import bac.vuongtoan.application.mywallet.adapters.IconAdapter;

public class AddCategoryActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private TabLayout tabLayout;
    private EditText etCategoryName;
    private RecyclerView recyclerViewIcons;
    private MaterialButton btnSaveCategory;
    private MaterialButton btnDeleteCategory;
    
    private IconAdapter iconAdapter;
    private boolean isIncome = false; // default Khoản chi
    private boolean isEditMode = false;
    private String editingCategoryId = null;

    // Danh sách các icon tùy chỉnh trong drawable
    private final int[] availableIcons = {
            R.drawable.ic_coffee,
            R.drawable.ic_communication,
            R.drawable.ic_entertainment,
            R.drawable.ic_family,
            R.drawable.ic_home_category,
            R.drawable.ic_hospital,
            R.drawable.ic_income,
            R.drawable.ic_investment,
            R.drawable.ic_learning,
            R.drawable.ic_meal,
            R.drawable.ic_other,
            R.drawable.ic_outgoing,
            R.drawable.ic_savings,
            R.drawable.ic_shopping,
            R.drawable.ic_transport
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_category);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.appBarAddCategory), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        initViews();
        setupListeners();
        setupIconRecycler();
        
        editingCategoryId = getIntent().getStringExtra("EXTRA_CATEGORY_ID");
        if (editingCategoryId != null) {
            isEditMode = true;
            loadCategoryData(editingCategoryId);
        }
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbarAddCategory);
        tabLayout = findViewById(R.id.tabLayoutCategoryType);
        etCategoryName = findViewById(R.id.etCategoryName);
        recyclerViewIcons = findViewById(R.id.recyclerViewIcons);
        btnSaveCategory = findViewById(R.id.btnSaveCategory);
        btnDeleteCategory = findViewById(R.id.btnDeleteCategory);
    }

    private void setupListeners() {
        toolbar.setNavigationOnClickListener(v -> finish());

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                isIncome = (tab.getPosition() == 1);
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        btnSaveCategory.setOnClickListener(v -> saveCategory());
        
        btnDeleteCategory.setOnClickListener(v -> {
            if (isEditMode && editingCategoryId != null) {
                bac.vuongtoan.application.mywallet.utils.CategoryManager.getInstance().deleteCategory(editingCategoryId);
                Toast.makeText(this, "Đã xóa danh mục", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void loadCategoryData(String id) {
        bac.vuongtoan.application.mywallet.models.Category category = bac.vuongtoan.application.mywallet.utils.CategoryManager.getInstance().getCategoryById(id);
        if (category == null) {
            finish();
            return;
        }

        toolbar.setTitle("Sửa danh mục");
        btnSaveCategory.setText("Cập nhật danh mục");
        btnDeleteCategory.setVisibility(android.view.View.VISIBLE);

        etCategoryName.setText(category.getName());
        isIncome = category.isIncome();
        tabLayout.getTabAt(isIncome ? 1 : 0).select();
        
        // Wait for recyclerView to be ready before selecting icon
        recyclerViewIcons.post(() -> iconAdapter.setSelectedIcon(category.getIconResId()));
    }

    private void setupIconRecycler() {
        // Hiển thị 5 cột icon
        recyclerViewIcons.setLayoutManager(new GridLayoutManager(this, 5));
        iconAdapter = new IconAdapter(availableIcons, iconResId -> {
            // Có thể xử lý khi một icon được chọn (nếu cần thiết)
        });
        recyclerViewIcons.setAdapter(iconAdapter);
    }

    private void saveCategory() {
        String categoryName = etCategoryName.getText().toString().trim();
        if (categoryName.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên danh mục", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedIcon = iconAdapter.getSelectedIcon();
        if (selectedIcon == -1) {
            Toast.makeText(this, "Vui lòng chọn 1 biểu tượng", Toast.LENGTH_SHORT).show();
            return;
        }

        String typeStr = isIncome ? "Thu" : "Chi";
        
        if (isEditMode) {
            bac.vuongtoan.application.mywallet.models.Category category = bac.vuongtoan.application.mywallet.utils.CategoryManager.getInstance().getCategoryById(editingCategoryId);
            if (category != null) {
                category.setName(categoryName);
                category.setIconResId(selectedIcon);
                category.setIncome(isIncome);
                bac.vuongtoan.application.mywallet.utils.CategoryManager.getInstance().updateCategory(category);
                Toast.makeText(this, "Đã cập nhật danh mục", Toast.LENGTH_SHORT).show();
            }
        } else {
            bac.vuongtoan.application.mywallet.models.Category newCategory = 
                new bac.vuongtoan.application.mywallet.models.Category(categoryName, selectedIcon, isIncome);
            bac.vuongtoan.application.mywallet.utils.CategoryManager.getInstance().addCategory(newCategory);
            Toast.makeText(this, "Đã lưu danh mục " + typeStr + ": " + categoryName, Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}
