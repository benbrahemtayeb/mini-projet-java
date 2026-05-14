package com.thinkgreen.model.emission;

public abstract class EmissionCategory {

    protected String label;
    protected double co2PerUnit;
    protected String unit;

    public EmissionCategory(String label, double co2PerUnit, String unit) {
        this.label = label;
        this.co2PerUnit = co2PerUnit;
        this.unit = unit;
    }
    public abstract double calculateCO2(double quantity);
    public abstract String getEcoTip();

    public abstract String getCategoryName();

    public String getLabel()     { return label; }
    public double getCo2PerUnit(){ return co2PerUnit; }
    public String getUnit()      { return unit; }

    @Override
    public String toString() {
        return String.format("[%s] %s - %.4f kg CO2/%s", getCategoryName(), label, co2PerUnit, unit);
    }
}
