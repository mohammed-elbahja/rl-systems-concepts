package com.pprdsystems.rl.examples.energy;

/**
 * Information available to a decision maker before an hourly battery operation.
 * All energy values are in kWh, prices are in USD/kWh and SoC is a fraction.
 *
 * @param hour current decision hour (0 through 23)
 * @param demandKwh expected facility demand during this hour
 * @param solarKwh available solar energy during this hour
 * @param storedEnergyKwh energy already stored at the beginning of the hour
 * @param stateOfCharge fraction of the battery's nominal capacity currently stored
 * @param purchasePricePerKwh grid import tariff for this hour
 * @param exportPricePerKwh grid export tariff for this hour
 */
public record EnergyObservation(int hour, double demandKwh, double solarKwh,
    double storedEnergyKwh, double stateOfCharge, double purchasePricePerKwh,
    double exportPricePerKwh) {

  /**
   * Rejects invalid numerical values and out-of-range hours or SoC.
   */
  public EnergyObservation {
    if (hour < 0 || hour >= 24) {
      throw new IllegalArgumentException("Hour must be between 0 and 23");
    }
    requireNonnegative(demandKwh, "demandKwh");
    requireNonnegative(solarKwh, "solarKwh");
    requireNonnegative(storedEnergyKwh, "storedEnergyKwh");
    requireNonnegative(purchasePricePerKwh, "purchasePricePerKwh");
    requireNonnegative(exportPricePerKwh, "exportPricePerKwh");
    if (!Double.isFinite(stateOfCharge) || stateOfCharge < 0 || stateOfCharge > 1) {
      throw new IllegalArgumentException("SoC must be a finite fraction in [0, 1]");
    }
  }

  /**
   * @return signed demand minus available solar, before battery or grid dispatch
   */
  public double netDemandKwh() {
    return demandKwh - solarKwh;
  }

  /**
   * @return demand remaining after available solar generation, never negative
   */
  public double deficitKwh() {
    return Math.max(0.0, netDemandKwh());
  }

  /**
   * @return solar energy exceeding facility demand, before storage or export
   */
  public double surplusKwh() {
    return Math.max(0.0, -netDemandKwh());
  }

  /**
   * Validates a finite quantity whose value must not be negative.
   */
  private static void requireNonnegative(double value, String name) {
    if (!Double.isFinite(value) || value < 0) {
      throw new IllegalArgumentException(name + " must be finite and nonnegative");
    }
  }
}
