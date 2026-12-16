package com.pprdsystems.rl.examples.energy;

/**
 * Immutable snapshot. stateOfCharge is a fraction, not a percentage.
 *
 * @param storedEnergyKwh
 * @param stateOfCharge
 */
public record BatteryState(double storedEnergyKwh, double stateOfCharge) {
}
