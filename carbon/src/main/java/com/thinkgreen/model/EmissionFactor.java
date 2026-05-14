package com.thinkgreen.model;

import com.thinkgreen.model.emission.*;

public class EmissionFactor {

    private int id;
    private String category;
    private String label;
    private double co2PerUnit;
    private String unit;

    public EmissionFactor() {}

    public EmissionFactor(int id, String category, String label, double co2PerUnit, String unit) {
        this.id = id;
        this.category   = category;
        this.label  = label;
        this.co2PerUnit = co2PerUnit;
        this.unit   = unit;
    }
    public EmissionCategory toCategory() {
        return switch (category) {
            case "TRANSPORT" -> new TransportEmission(label, co2PerUnit, unit);
            case "FOOD"  -> new FoodEmission(label, co2PerUnit, unit);
            case "ENERGY"-> new EnergyEmission(label, co2PerUnit, unit);
            case "WASTE" -> new WasteEmission(label, co2PerUnit, unit);
            default  -> new GenericEmission(category, label, co2PerUnit, unit);
        };
    }

    public int getId() { return id; }
    public String getCategory() { return category; }
    public String getLabel()  { return label; }
    public double getCo2PerUnit() { return co2PerUnit; }
    public String getUnit() { return unit; }

    public void setId(int id) { this.id = id; }
    public void setCategory(String c) { this.category = c; }
    public void setLabel(String l) { this.label = l; }
    public void setCo2PerUnit(double v) { this.co2PerUnit = v; }
    public void setUnit(String u) { this.unit = u; }

    @Override
    public String toString() {
    return label + "  (" + co2PerUnit + " kg CO2/" + unit + ")";
    }
}
