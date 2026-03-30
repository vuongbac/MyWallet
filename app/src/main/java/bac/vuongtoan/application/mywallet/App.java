package bac.vuongtoan.application.mywallet;

import android.app.Application;

import bac.vuongtoan.application.mywallet.utils.CategoryManager;
import bac.vuongtoan.application.mywallet.utils.TransactionManager;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        CategoryManager.init(this);
        TransactionManager.init(this);
    }
}
