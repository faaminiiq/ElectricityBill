package com.example.electricitybill;

public class BillCalculator {

    /** Block tariff (RM per kWh): 1-200, 201-300, 301-600, 601 onwards */
    public static double totalCharges(int units) {
        double total = 0;
        int remaining = units;

        int block = Math.min(remaining, 200);
        total += block * 0.218;
        remaining -= block;

        block = Math.min(remaining, 100);
        total += block * 0.334;
        remaining -= block;

        block = Math.min(remaining, 300);
        total += block * 0.516;
        remaining -= block;

        total += remaining * 0.546;
        return total;
    }

    /** Final = total - (total * rebate%) */
    public static double finalCost(double total, double rebatePercent) {
        return total - (total * rebatePercent / 100.0);
    }
}