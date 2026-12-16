package com.pprdsystems.rl.examples.energy;

/**
 * Energy accounting for one operation. Input = output + loss.
 *
 * @param operation
 * @param requestedEnergyKwh
 * @param inputEnergyKwh
 * @param outputEnergyKwh
 * @param energyLossKwh
 * @param before
 * @param after
 */
public record BatteryOperationResult(
    Operation operation,
    double requestedEnergyKwh,
    double inputEnergyKwh,
    double outputEnergyKwh,
    double energyLossKwh,
    BatteryState before,
    BatteryState after) {

  /**
   *
   */
  public enum Operation {
    CHARGE, DISCHARGE
  }
}
