package com.thinkgreen.model.emission;
public class TransportEmission extends EmissionCategory {

    public TransportEmission(String label, double co2PerUnit, String unit) {
        super(label, co2PerUnit, unit);
    }

    @Override
    public double calculateCO2(double quantity) {
        return quantity * co2PerUnit;
    }

    @Override
    public String getEcoTip() {
        return "Préférez les transports en commun ou le covoiturage.\n"
             + "Un trajet à vélo émet 0 kg de CO2 !";
    }

    @Override
    public String getCategoryName() {
        return "Transport";
    }
}
