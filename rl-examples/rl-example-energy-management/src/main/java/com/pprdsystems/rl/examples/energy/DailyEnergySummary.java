package com.pprdsystems.rl.examples.energy;

import java.util.List;

/**
 * Daily totals from validated hourly records; no rounding before aggregation.
 *
 * @param demandKwh
 * @param solarKwh
 * @param chargeKwh
 * @param dischargeKwh
 * @param lossKwh
 * @param importKwh
 * @param exportKwh
 * @param unmetKwh
 * @param curtailedKwh
 * @param initialStoredKwh
 * @param finalStoredKwh
 * @param purchaseCostUsd
 * @param exportRevenueUsd
 */
public record DailyEnergySummary(double demandKwh, double solarKwh, double chargeKwh,
    double dischargeKwh, double lossKwh, double importKwh, double exportKwh,
    double unmetKwh, double curtailedKwh, double initialStoredKwh, double finalStoredKwh,
    double purchaseCostUsd, double exportRevenueUsd) {

  /**
   *
   * @param rows
   * @param battery
   * @param grid
   * @param prices
   * @return
   */
  public static DailyEnergySummary fromValidatedDay(List<HourlyEnergyBalance> rows,
      BatteryConfiguration battery, GridConfiguration grid, ElectricityPriceSchedule prices) {
    List<HourlyEnergyBalance> day = List.copyOf(rows);
    new EnergyBalanceValidator().validateDay(day, battery, grid, prices);
    double[] totals = new double[11];
    for (HourlyEnergyBalance r : day) {
      double[] values = {r.demandKwh(), r.solarKwh(), r.batteryChargeKwh(),
          r.batteryDischargeKwh(), r.batteryLossKwh(), r.gridImportKwh(), r.gridExportKwh(),
          r.unmetDemandKwh(), r.curtailedSolarKwh(), r.purchaseCostUsd(), r.exportRevenueUsd()};
      for (int i = 0; i < totals.length; i++) {
        totals[i] += values[i];
      }
    }
    return new DailyEnergySummary(totals[0], totals[1], totals[2], totals[3], totals[4],
        totals[5], totals[6], totals[7], totals[8], day.getFirst().batteryBefore().storedEnergyKwh(),
        day.getLast().batteryAfter().storedEnergyKwh(), totals[9], totals[10]);
  }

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
  public double systemResidualKwh() {
    return solarKwh + importKwh + initialStoredKwh - (demandKwh - unmetKwh)
        - exportKwh - curtailedKwh - finalStoredKwh - lossKwh;
  }
}
