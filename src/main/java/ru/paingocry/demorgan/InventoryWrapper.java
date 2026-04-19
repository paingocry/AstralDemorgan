package ru.paingocry.demorgan;


public class InventoryWrapper {
    private final int year;
    private final int month;
    private final int page;
    private final boolean monthCategory;

    public InventoryWrapper(int year, int month, int page, boolean monthCategory) {
        this.year = year;
        this.month = month;
        this.page = page;
        this.monthCategory = monthCategory;
    }

    public int getYear() {
        return year;
    }

    public int getMonth() {
        return month;
    }

    public int getPage() {
        return page;
    }

    public boolean isMonthCategory() {
        return monthCategory;
    }

    public InventoryWrapper withPage(int newPage) {
        return new InventoryWrapper(year, month, newPage, monthCategory);
    }
}