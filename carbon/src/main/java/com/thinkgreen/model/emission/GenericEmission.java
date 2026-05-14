package com.thinkgreen.model.emission;
public class GenericEmission extends EmissionCategory {

    private final String categoryName;

    public GenericEmission(String categoryName, String label, double co2PerUnit, String unit) {
        super(label, co2PerUnit, unit);
        this.categoryName = categoryName;
    }

    @Override
    public double calculateCO2(double quantity) {
        return quantity * co2PerUnit;
    }

    @Override
    public String getEcoTip() {
        return "Réduisez votre consommation pour diminuer votre empreinte carbone.";
    }

    @Override
    public String getCategoryName() {
        return categoryName;
    }
}
