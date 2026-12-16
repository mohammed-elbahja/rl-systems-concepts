package com.pprdsystems.rl.examples.energy;

/**
 * Prices in USD per kWh; negative prices are outside this introductory model.
 *
 * @param purchasePricePerKwh
 * @param exportPricePerKwh
 */
public record ElectricityTariff(double purchasePricePerKwh, double exportPricePerKwh) {

  /**
   *
   * @param purchasePricePerKwh
   * @param exportPricePerKwh
   */
  public ElectricityTariff {
    if (!Double.isFinite(purchasePricePerKwh) || purchasePricePerKwh < 0
        || !Double.isFinite(exportPricePerKwh) || exportPricePerKwh < 0) {
      throw new IllegalArgumentException("Prices must be finite and nonnegative");
    }
  }
}
