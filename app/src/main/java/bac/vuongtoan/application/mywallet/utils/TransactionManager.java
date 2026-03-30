package bac.vuongtoan.application.mywallet.utils;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;

import bac.vuongtoan.application.mywallet.database.DatabaseHelper;
import bac.vuongtoan.application.mywallet.models.Transaction;

public class TransactionManager {
    private static TransactionManager instance;
    private DatabaseHelper dbHelper;

    private TransactionManager(Context context) {
        dbHelper = new DatabaseHelper(context.getApplicationContext());
        
        if (dbHelper.getAllTransactions().isEmpty()) {
            dbHelper.insertTransaction(new Transaction("Lương tháng", "25/03/2026", 15000000, true));
            dbHelper.insertTransaction(new Transaction("Thưởng dự án", "20/03/2026", 3000000, true));
            dbHelper.insertTransaction(new Transaction("Lì xì đỏ", "10/03/2026", 500000, true));
            dbHelper.insertTransaction(new Transaction("Thu nhập khác", "05/03/2026", 1200000, true));

            dbHelper.insertTransaction(new Transaction("Tiền nhà", "05/03/2026", 3500000, false));
            dbHelper.insertTransaction(new Transaction("Ăn uống", "26/03/2026", 400000, false));
            dbHelper.insertTransaction(new Transaction("Mua sắm", "15/03/2026", 1200000, false));
            dbHelper.insertTransaction(new Transaction("Hóa đơn điện nước", "22/03/2026", 800000, false));
            dbHelper.insertTransaction(new Transaction("Xem phim", "18/03/2026", 150000, false));
        }
    }

    public static void init(Context context) {
        if (instance == null) {
            instance = new TransactionManager(context);
        }
    }

    public static TransactionManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("TransactionManager is not initialized");
        }
        return instance;
    }

    public List<Transaction> getTransactions() {
        return dbHelper.getAllTransactions();
    }

    public Transaction getTransactionById(String id) {
        for (Transaction t : getTransactions()) {
            if (t.getId().equals(id)) {
                return t;
            }
        }
        return null;
    }

    public void addTransaction(Transaction t) {
        dbHelper.insertTransaction(t);
    }

    public void updateTransaction(Transaction updatedTransaction) {
        dbHelper.updateTransaction(updatedTransaction);
    }

    public void deleteTransaction(String id) {
        dbHelper.deleteTransaction(id);
    }
}
