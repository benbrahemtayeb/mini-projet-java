package com.thinkgreen.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
public class CarbonReport {

    private int id;
    private int userId;
    private LocalDate reportDate;
    private double totalCo2;
    private double transportCo2;
    private double foodCo2;
    private double energyCo2;
    private double wasteCo2;
    private List<ReportItem> items;

    public CarbonReport() {
    items = new ArrayList<>();
    }

    public CarbonReport(int id, int userId, LocalDate reportDate, double totalCo2, double transportCo2,
    double foodCo2,  double energyCo2) {
        this.id   = id;
        this.userId   = userId;
        this.reportDate   = reportDate;
        this.totalCo2 = totalCo2;
        this.transportCo2 = transportCo2;
        this.foodCo2  = foodCo2;
        this.energyCo2= energyCo2;
        this.items= new ArrayList<>();
    }

    public void recalculate() {
        transportCo2 = 0; foodCo2 = 0; energyCo2 = 0; wasteCo2 = 0;
        totalCo2 = 0;
        for (ReportItem item : items) {
            double co2 = item.getCo2Amount();
            totalCo2 += co2;
            switch (item.getEmissionFactor().getCategory()) {
                case "TRANSPORT" -> transportCo2 += co2;
                case "FOOD"  -> foodCo2  += co2;
                case "ENERGY"-> energyCo2+= co2;
                case "WASTE" -> wasteCo2 += co2;
            }
        }
    }

    public int   getId()   { return id; }
    public int   getUserId()   { return userId; }
    public LocalDate getReportDate()   { return reportDate; }
    public double getTotalCo2() { return totalCo2; }
    public double getTransportCo2() { return transportCo2; }
    public double getFoodCo2()  { return foodCo2; }
    public double getEnergyCo2(){ return energyCo2; }
    public double getWasteCo2() { return wasteCo2; }
    public List<ReportItem> getItems() { return items; }

    public void setId(int id) { this.id = id; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setReportDate(LocalDate d){ this.reportDate = d; }
    public void setTotalCo2(double v) { this.totalCo2 = v; }
    public void setTransportCo2(double v) { this.transportCo2 = v; }
    public void setFoodCo2(double v)  { this.foodCo2 = v; }
    public void setEnergyCo2(double v){ this.energyCo2 = v; }
    public void setWasteCo2(double v) { this.wasteCo2 = v; }
    public void setItems(List<ReportItem> items)  { this.items = items; }
    public void addItem(ReportItem item)  { items.add(item); }
}
