package com.pprdsystems.rl.examples.energy;

import java.util.Objects;

/**
 * Stateless grid connection model. Each call represents an independent interval.
 */
public final class ElectricityGrid {
  private final GridConfiguration configuration;

  /**
   *
   * @param configuration
   */
  public ElectricityGrid(GridConfiguration configuration) {
    this.configuration = Objects.requireNonNull(configuration);
  }

  /**
   *
   * @param requestedEnergyKwh
   * @param durationHours
   * @param tariff
   * @return
   */
  public GridOperationResult importEnergy(double requestedEnergyKwh, double durationHours,
      ElectricityTariff tariff) {
    return transfer(GridOperationResult.Operation.IMPORT, requestedEnergyKwh, durationHours, tariff);
  }

  /**
   *
   * @param requestedEnergyKwh
   * @param durationHours
   * @param tariff
   * @return
   */
  public GridOperationResult exportEnergy(double requestedEnergyKwh, double durationHours,
      ElectricityTariff tariff) {
    return transfer(GridOperationResult.Operation.EXPORT, requestedEnergyKwh, durationHours, tariff);
  }

  /**
   *
   * @param operation
   * @param requestedEnergyKwh
   * @param durationHours
   * @param tariff
   * @return
   */
  private GridOperationResult transfer(GridOperationResult.Operation operation,
      double requestedEnergyKwh, double durationHours, ElectricityTariff tariff) {
    Objects.requireNonNull(tariff);
    if (!Double.isFinite(requestedEnergyKwh) || requestedEnergyKwh < 0
        || !Double.isFinite(durationHours) || durationHours <= 0) {
      throw new IllegalArgumentException("Energy must be nonnegative and duration positive; both finite");
    }
    boolean importing = operation == GridOperationResult.Operation.IMPORT;
    double limitKw = importing ? configuration.maxImportPowerKw() : configuration.maxExportPowerKw();
    double transferred = Math.min(requestedEnergyKwh, limitKw * durationHours);
    double cost = importing ? transferred * tariff.purchasePricePerKwh() : 0.0;
    double revenue = importing ? 0.0 : transferred * tariff.exportPricePerKwh();
    if (!Double.isFinite(cost) || !Double.isFinite(revenue)) {
      throw new IllegalArgumentException("Monetary result exceeds numeric range");
    }
    return new GridOperationResult(operation, requestedEnergyKwh, transferred,
        requestedEnergyKwh - transferred, cost, revenue);
  }
}
