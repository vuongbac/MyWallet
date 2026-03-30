package bac.vuongtoan.application.mywallet.models;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import java.util.UUID;

public class Transaction {
    private String id;
    private String title;
    private String time;
    private long amountValue;
    private boolean isIncome; // true: Khoản thu, false: Khoản chi

    public Transaction(String title, String time, long amountValue, boolean isIncome) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.time = time;
        this.amountValue = amountValue;
        this.isIncome = isIncome;
    }

    public Transaction(String id, String title, String time, long amountValue, boolean isIncome) {
        this.id = id;
        this.title = title;
        this.time = time;
        this.amountValue = amountValue;
        this.isIncome = isIncome;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getTime() { return time; }
    public long getAmountValue() { return amountValue; }
    public boolean isIncome() { return isIncome; }
    
    // Setters for editing
    public void setTitle(String title) { this.title = title; }
    public void setTime(String time) { this.time = time; }
    public void setAmountValue(long amountValue) { this.amountValue = amountValue; }
    public void setIncome(boolean income) { isIncome = income; }

    // Helper format cho Amount
    public String getDisplayAmount() {
        String sign = isIncome ? "+ " : "- ";
        return sign + String.format(Locale.getDefault(), "%,d", amountValue).replace(',', '.') + " VND";
    }

    // Helper cho Date sort
    public Date getDate() {
        try {
            return new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(time);
        } catch (ParseException e) {
            return new Date(0);
        }
    }
}
