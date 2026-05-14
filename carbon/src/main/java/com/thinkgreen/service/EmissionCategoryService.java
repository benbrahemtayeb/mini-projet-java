package com.thinkgreen.service;

import com.thinkgreen.dao.EmissionCategoryDAO;
import com.thinkgreen.dao.EmissionFactorDAO;
import com.thinkgreen.model.EmissionFactor;

import java.sql.SQLException;
import java.util.List;

public class EmissionCategoryService {

    private final EmissionCategoryDAO catDAO = new EmissionCategoryDAO();
    private final EmissionFactorDAO factorDAO = new EmissionFactorDAO();
    public List<String> getAllCategoryNames() throws SQLException {
        return catDAO.findAllNames();
    }
    public void addCategory(String name, String unit) throws SQLException {
        if (name == null || name.isBlank() || unit == null || unit.isBlank()) {
            throw new IllegalArgumentException("Remplissez le nom et l'unité.");
        }
        if (name.trim().length() > 50) {
            throw new IllegalArgumentException("Le nom ne doit pas dépasser 50 caractères.");
        }
        if (catDAO.exists(name)) {
            throw new IllegalArgumentException("La catégorie \"" + name.toUpperCase().trim() + "\" existe déjà.");
        }
        catDAO.save(name, unit);
    }
    public List<EmissionFactor> getAllFactors() throws SQLException {
        return factorDAO.findAll();
    }
    public List<EmissionFactor> getFactorsByCategory(String category) throws SQLException {
        return factorDAO.findByCategory(category);
    }
    public EmissionFactor addFactor(String category, String label, String co2Text, String unit) throws SQLException {
        if (category == null || label == null || label.isBlank()
                || co2Text == null || co2Text.isBlank()
                || unit == null || unit.isBlank()) {
            throw new IllegalArgumentException("Remplissez tous les champs.");
        }

        double co2PerUnit;
        try {
            co2PerUnit = Double.parseDouble(co2Text.trim().replace(",", "."));
            if (co2PerUnit <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Le facteur CO2 doit être un nombre positif.");
        }

        EmissionFactor ef = new EmissionFactor(0, category, label.trim(), co2PerUnit, unit.trim());
        factorDAO.save(ef);
        return ef;
    }

    public void deleteFactor(int factorId) throws SQLException {
        factorDAO.delete(factorId);
    }
}
