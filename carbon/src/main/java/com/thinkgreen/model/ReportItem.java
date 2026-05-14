package com.thinkgreen.model;
public class ReportItem {

    private int id;
    private int reportId;
    private EmissionFactor emissionFactor;
    private double  quantity;
    private double co2Amount;

    public ReportItem() {}

    public ReportItem(EmissionFactor factor, double quantity, double co2Amount) {
    this.emissionFactor = factor;
    this.quantity  = quantity;
    this.co2Amount  = co2Amount;
    }

    public int getId() { return id; }
    public int getReportId() { return reportId; }
    public EmissionFactor getEmissionFactor(){ return emissionFactor; }
    public double getQuantity() { return quantity; }
    public double  getCo2Amount() { return co2Amount; }
    public String getLabelDisplay() { return emissionFactor != null ? emissionFactor.getLabel() : ""; }
    public String getCategoryDisplay() { return emissionFactor != null ? emissionFactor.getCategory() : ""; }
    public String getQuantityDisplay() {
    return String.format("%.2f %s", quantity, emissionFactor != null ? emissionFactor.getUnit() : "");
    }
    public String getCo2Display() { return String.format("%.4f kg", co2Amount); }

    public void setId(int id) { this.id = id; }
    public void setReportId(int reportId) { this.reportId = reportId; }
    public void setEmissionFactor(EmissionFactor ef)  { this.emissionFactor = ef; }
    public void setQuantity(double quantity)  { this.quantity = quantity; }
    public void setCo2Amount(double co2Amount){ this.co2Amount = co2Amount; }
    }
