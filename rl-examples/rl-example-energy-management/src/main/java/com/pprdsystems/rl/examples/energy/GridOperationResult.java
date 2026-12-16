package com.pprdsystems.rl.examples.energy;

/**
 *
 * @param operation
 * @param requestedEnergyKwh
 * @param transferredEnergyKwh
 * @param unfulfilledEnergyKwh
 * @param costUsd
 * @param revenueUsd
 */
public record GridOperationResult(Operation operation, double requestedEnergyKwh,
    double transferredEnergyKwh, double unfulfilledEnergyKwh,
    double costUsd, double revenueUsd) {

  /**
   *
   */
  public enum Operation { IMPORT, EXPORT }

  /**
   *
   * @return
   */
  public double netCostUsd() {
    return costUsd - revenueUsd;
  }
}
