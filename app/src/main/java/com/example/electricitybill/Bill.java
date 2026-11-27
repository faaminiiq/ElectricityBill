package com.example.electricitybill;

public class Bill {
    public int id;
    public String month;
    public int monthIndex;
    public int units;
    public double rebate;      // percent
    public double total;
    public double finalCost;

    public Bill(int id, String month, int monthIndex, int units,
                double rebate, double total, double finalCost) {
        this.id = id;
        this.month = month;
        this.monthIndex = monthIndex;
        this.units = units;
        this.rebate = rebate;
        this.total = total;
        this.finalCost = finalCost;
    }
}