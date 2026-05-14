package com.thinkgreen.model.emission;

public class EnergyEmission extends EmissionCategory {

    public EnergyEmission(String label, double co2PerUnit, String unit) {
        super(label, co2PerUnit, unit);
    }

    @Override
    public double calculateCO2(double quantity) {
        return quantity * co2PerUnit;
    }

    @Override
    public String getEcoTip() {
        return "Éteignez les appareils en veille.\n"
             + "Passez à un fournisseur d'énergie renouvelable.";
    }

    @Override
    public String getCategoryName() {
        return "Énergie";
    }
}
