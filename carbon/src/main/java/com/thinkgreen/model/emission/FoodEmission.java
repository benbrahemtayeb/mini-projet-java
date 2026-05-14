package com.thinkgreen.model.emission;
public class FoodEmission extends EmissionCategory {

    private static final double WASTE_FACTOR = 1.15;

    public FoodEmission(String label, double co2PerUnit, String unit) {
        super(label, co2PerUnit, unit);
    }

    @Override
    public double calculateCO2(double quantity) {

        return quantity * co2PerUnit * WASTE_FACTOR;
    }

    @Override
    public String getEcoTip() {
        return "Réduisez votre consommation de viande rouge.\n"
             + "1 kg de boeuf émet autant qu'un trajet de 130 km en voiture.";
    }

    @Override
    public String getCategoryName() {
        return "Alimentation";
    }
}
