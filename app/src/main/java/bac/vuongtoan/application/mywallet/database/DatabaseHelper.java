package bac.vuongtoan.application.mywallet.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import bac.vuongtoan.application.mywallet.models.Category;
import bac.vuongtoan.application.mywallet.models.Transaction;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "MyWallet.db";
    private static final int DATABASE_VERSION = 3;

    // Bảng Categories
    private static final String TABLE_CATEGORIES = "categories";
    private static final String COL_CAT_ID = "id";
    private static final String COL_CAT_NAME = "name";
    private static final String COL_CAT_ICON = "iconResId";
    private static final String COL_CAT_INCOME = "isIncome";

    // Bảng Transactions
    private static final String TABLE_TRANSACTIONS = "transactions";
    private static final String COL_TX_ID = "id";
    private static final String COL_TX_TITLE = "title";
    private static final String COL_TX_TIME = "time";
    private static final String COL_TX_AMOUNT = "amountValue";
    private static final String COL_TX_INCOME = "isIncome";
    private static final String COL_TX_NOTE = "note";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tạo bảng thông tin danh mục
        String createCategoriesTable = "CREATE TABLE " + TABLE_CATEGORIES + " (" +
                COL_CAT_ID + " TEXT PRIMARY KEY, " +
                COL_CAT_NAME + " TEXT, " +
                COL_CAT_ICON + " INTEGER, " +
                COL_CAT_INCOME + " INTEGER)";
        db.execSQL(createCategoriesTable);

        // Tạo bảng giao dịch
        String createTransactionsTable = "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                COL_TX_ID + " TEXT PRIMARY KEY, " +
                COL_TX_TITLE + " TEXT, " +
                COL_TX_TIME + " TEXT, " +
                COL_TX_AMOUNT + " REAL, " +
                COL_TX_INCOME + " INTEGER, " +
                COL_TX_NOTE + " TEXT)";
        db.execSQL(createTransactionsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        onCreate(db);
    }

    // --- CATEGORY CRUD ---
    public long insertCategory(Category category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CAT_ID, category.getId());
        values.put(COL_CAT_NAME, category.getName());
        values.put(COL_CAT_ICON, category.getIconResId());
        values.put(COL_CAT_INCOME, category.isIncome() ? 1 : 0);
        long result = db.insert(TABLE_CATEGORIES, null, values);
        db.close();
        return result;
    }

    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CATEGORIES, null);

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(0);
                String name = cursor.getString(1);
                int icon = cursor.getInt(2);
                boolean isIncome = cursor.getInt(3) == 1;
                list.add(new Category(id, name, icon, isIncome));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void updateCategory(Category category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CAT_NAME, category.getName());
        values.put(COL_CAT_ICON, category.getIconResId());
        values.put(COL_CAT_INCOME, category.isIncome() ? 1 : 0);
        db.update(TABLE_CATEGORIES, values, COL_CAT_ID + "=?", new String[]{category.getId()});
        db.close();
    }

    public void deleteCategory(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CATEGORIES, COL_CAT_ID + "=?", new String[]{id});
        db.close();
    }

    // --- TRANSACTION CRUD ---
    public long insertTransaction(Transaction tx) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TX_ID, tx.getId());
        values.put(COL_TX_TITLE, tx.getTitle());
        values.put(COL_TX_TIME, tx.getTime());
        values.put(COL_TX_AMOUNT, tx.getAmountValue());
        values.put(COL_TX_INCOME, tx.isIncome() ? 1 : 0);
        values.put(COL_TX_NOTE, tx.getNote());
        long result = db.insert(TABLE_TRANSACTIONS, null, values);
        db.close();
        return result;
    }

    public List<Transaction> getAllTransactions() {
        List<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TRANSACTIONS, null);

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(0);
                String title = cursor.getString(1);
                String time = cursor.getString(2);
                long amount = cursor.getLong(3);
                boolean isIncome = cursor.getInt(4) == 1;
                String note = cursor.getString(5);
                list.add(new Transaction(id, title, time, amount, isIncome, note));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void updateTransaction(Transaction tx) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TX_TITLE, tx.getTitle());
        values.put(COL_TX_TIME, tx.getTime());
        values.put(COL_TX_AMOUNT, tx.getAmountValue());
        values.put(COL_TX_INCOME, tx.isIncome() ? 1 : 0);
        values.put(COL_TX_NOTE, tx.getNote());
        db.update(TABLE_TRANSACTIONS, values, COL_TX_ID + "=?", new String[]{tx.getId()});
        db.close();
    }

    public void deleteTransaction(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TRANSACTIONS, COL_TX_ID + "=?", new String[]{id});
        db.close();
    }
}
