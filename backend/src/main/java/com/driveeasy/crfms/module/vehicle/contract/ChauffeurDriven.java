package com.driveeasy.crfms.module.vehicle.contract;

/**
 * Liskov Substitution Principle (LSP):
 * Implemented by vehicle categories that support chauffeur-driven rentals.
 */
public interface ChauffeurDriven {
    double CHAUFFEUR_DAILY_RATE = 2500.0;

    default boolean isChauffeurSupported() {
        return true;
    }
}
