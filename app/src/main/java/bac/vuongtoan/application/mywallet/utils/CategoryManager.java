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
        
        if (dbHelper.getAllCategories().isEmpty()) {
            dbHelper.insertCategory(new Category("Khoản thu", R.drawable.ic_income, true));
            dbHelper.insertCategory(new Category("Khoản chi", R.drawable.ic_outgoing, false));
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

    public Category getCategoryByName(String name) {
        for (Category c : getAllCategories()) {
            if (c.getName().equals(name)) return c;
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
