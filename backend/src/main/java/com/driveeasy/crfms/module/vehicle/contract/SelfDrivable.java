package com.driveeasy.crfms.module.vehicle.contract;

/**
 * Liskov Substitution Principle (LSP):
 * Implemented ONLY by vehicle categories that support self-drive rentals
 * (Economy, Sedan, SUV, Van). LuxuryCar does NOT implement this interface.
 */
public interface SelfDrivable {
    default boolean isSelfDriveSupported() {
        return true;
    }
}
