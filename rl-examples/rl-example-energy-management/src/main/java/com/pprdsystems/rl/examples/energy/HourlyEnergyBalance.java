package com.pprdsystems.rl.examples.energy;

/**
 * Immutable accounting for a one-hour interval; all energy quantities are kWh.
 *
 * @param hour
 * @param demandKwh
 * @param solarKwh
 * @param requestedBatteryEnergyKwh
 * @param batteryChargeKwh
 * @param batteryDischargeKwh
 * @param batteryLossKwh
 * @param batteryBefore
 * @param batteryAfter
 * @param gridImportKwh
 * @param gridExportKwh
 * @param unmetDemandKwh
 * @param curtailedSolarKwh
 * @param purchaseCostUsd
 * @param exportRevenueUsd
 */
public record HourlyEnergyBalance(
    int hour, double demandKwh, double solarKwh, double requestedBatteryEnergyKwh,
    double batteryChargeKwh, double batteryDischargeKwh, double batteryLossKwh,
    BatteryState batteryBefore, BatteryState batteryAfter,
    double gridImportKwh, double gridExportKwh, double unmetDemandKwh,
    double curtailedSolarKwh, double purchaseCostUsd, double exportRevenueUsd) {

  /**
   *
   * @return
   */
  public double netCostUsd() {
    return purchaseCostUsd - exportRevenueUsd;
  }

  /**
   *
   * @return
   */
  public double balanceResidualKwh() {
    return solarKwh + gridImportKwh + batteryDischargeKwh + unmetDemandKwh
        - demandKwh - batteryChargeKwh - gridExportKwh - curtailedSolarKwh;
  }
}
