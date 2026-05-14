package com.thinkgreen.model.emission;
public class WasteEmission extends EmissionCategory {

    public WasteEmission(String label, double co2PerUnit, String unit) {
        super(label, co2PerUnit, unit);
    }

    @Override
    public double calculateCO2(double quantity) {
        return quantity * co2PerUnit;
    }

    @Override
    public String getEcoTip() {
        return "Triez vos déchets et compostez vos déchets organiques.\n"
             + "Recycler 1 kg d'aluminium économise 8 kg de CO2.";
    }

    @Override
    public String getCategoryName() {
        return "Déchets";
    }
}
