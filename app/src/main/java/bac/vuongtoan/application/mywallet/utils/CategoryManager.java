package bac.vuongtoan.application.mywallet.utils;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;

import bac.vuongtoan.application.mywallet.R;
import bac.vuongtoan.application.mywallet.database.DatabaseHelper;
import bac.vuongtoan.application.mywallet.models.Category;

public class CategoryManager {
    private static CategoryManager instance;
    private DatabaseHelper dbHelper;

    private CategoryManager(Context context) {
        dbHelper = new DatabaseHelper(context.getApplicationContext());
        
        // Populate default if empty
        if (dbHelper.getAllCategories().isEmpty()) {
            dbHelper.insertCategory(new Category("Ăn uống", R.drawable.ic_meal, false));
            dbHelper.insertCategory(new Category("Đi lại", R.drawable.ic_transport, false));
            dbHelper.insertCategory(new Category("Gia đình", R.drawable.ic_family, false));
            dbHelper.insertCategory(new Category("Lương", R.drawable.ic_income, true));
            dbHelper.insertCategory(new Category("Đầu tư", R.drawable.ic_investment, true));
        }
    }

    public static void init(Context context) {
        if (instance == null) {
            instance = new CategoryManager(context);
        }
    }

    public static CategoryManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("CategoryManager is not initialized, call init() first.");
        }
        return instance;
    }

    public void addCategory(Category category) {
        dbHelper.insertCategory(category);
    }

    public void updateCategory(Category category) {
        dbHelper.updateCategory(category);
    }
    
    public void deleteCategory(String id) {
        dbHelper.deleteCategory(id);
    }

    public List<Category> getAllCategories() {
        return dbHelper.getAllCategories();
    }

    public Category getCategoryById(String id) {
        for (Category c : getAllCategories()) {
            if (c.getId().equals(id)) return c;
        }
        return null;
    }

    public List<Category> getCategories(boolean isIncome) {
        List<Category> all = dbHelper.getAllCategories();
        List<Category> result = new ArrayList<>();
        for (Category c : all) {
            if (c.isIncome() == isIncome) {
                result.add(c);
            }
        }
        return result;
    }
}
