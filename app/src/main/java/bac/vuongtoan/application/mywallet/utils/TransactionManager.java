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
