package com.example.electricitybillestimator;

public class BillModel {
    private int id;
    private String month;
    private double unit;
    private double totalCharges;
    private int rebate;
    private double finalCost;

    public BillModel(int id, String month, double unit, double totalCharges, int rebate, double finalCost) {
        this.id = id;
        this.month = month;
        this.unit = unit;
        this.totalCharges = totalCharges;
        this.rebate = rebate;
        this.finalCost = finalCost;
    }

    public int getId() {
        return id;
    }

    public String getMonth() {
        return month;
    }

    public double getUnit() {
        return unit;
    }

    public double getTotalCharges() {
        return totalCharges;
    }

    public int getRebate() {
        return rebate;
    }

    public double getFinalCost() {
        return finalCost;
    }
}