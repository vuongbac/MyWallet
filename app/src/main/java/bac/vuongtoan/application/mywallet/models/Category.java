package bac.vuongtoan.application.mywallet.models;

import java.util.UUID;

public class Category {
    private String id;
    private String name;
    private int iconResId;
    private boolean isIncome;

    public Category(String name, int iconResId, boolean isIncome) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.iconResId = iconResId;
        this.isIncome = isIncome;
    }

    public Category(String id, String name, int iconResId, boolean isIncome) {
        this.id = id;
        this.name = name;
        this.iconResId = iconResId;
        this.isIncome = isIncome;
    }

    public String getId() { return id; }

    public String getName() {
        return name;
    }

    public int getIconResId() {
        return iconResId;
    }

    public boolean isIncome() {
        return isIncome;
    }

    public void setName(String name) { this.name = name; }
    public void setIconResId(int iconResId) { this.iconResId = iconResId; }
    public void setIncome(boolean income) { isIncome = income; }

    @Override
    public String toString() {
        return name;
    }
}
