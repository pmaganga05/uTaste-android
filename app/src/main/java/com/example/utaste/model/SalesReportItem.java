package com.example.utaste.model;

public class SalesReportItem {
    public String recipeName;
    public int totalSales;
    public float avgRating;

    public SalesReportItem(String recipeName, int totalSales, float avgRating) {
        this.recipeName = recipeName;
        this.totalSales = totalSales;
        this.avgRating = avgRating;
    }
}
