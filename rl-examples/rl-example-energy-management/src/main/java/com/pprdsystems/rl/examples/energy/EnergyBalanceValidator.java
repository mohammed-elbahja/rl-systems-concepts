package com.pprdsystems.rl.examples.energy;

import java.util.List;
import java.util.Objects;

/**
 * Independently reconciles a complete day against physical and tariff constraints.
 */
public final class EnergyBalanceValidator {
  private static final double TOLERANCE = 1e-8;

  /**
   *
   * @param rows
   * @param battery
   * @param grid
   * @param prices
   */
  public void validateDay(List<HourlyEnergyBalance> rows, BatteryConfiguration battery,
      GridConfiguration grid, ElectricityPriceSchedule prices) {
    Objects.requireNonNull(rows);
    Objects.requireNonNull(battery);
    Objects.requireNonNull(grid);
    Objects.requireNonNull(prices);
    if (rows.size() != 24) {
      throw new IllegalArgumentException("Expected 24 hourly balances");
    }
    double previous = battery.initialStoredEnergyKwh();
    for (int hour = 0; hour < 24; hour++) {
      HourlyEnergyBalance r = rows.get(hour);
      require(r.hour() == hour, hour, "hour sequence");
      for (double value : new double[] {r.demandKwh(), r.solarKwh(), r.batteryChargeKwh(),
          r.batteryDischargeKwh(), r.batteryLossKwh(), r.gridImportKwh(), r.gridExportKwh(),
          r.unmetDemandKwh(), r.curtailedSolarKwh(), r.purchaseCostUsd(), r.exportRevenueUsd()}) {
        require(Double.isFinite(value) && value >= 0, hour, "nonnegative finite quantity");
      }
      double request = r.requestedBatteryEnergyKwh();
      require(Double.isFinite(request), hour, "finite request");
      double charge = r.batteryChargeKwh();
      double discharge = r.batteryDischargeKwh();
      require(charge <= Math.max(0, request) + TOLERANCE, hour, "charge request");
      require(discharge <= Math.max(0, -request) + TOLERANCE, hour, "discharge request");
      require(charge <= battery.maxChargePowerKw() + TOLERANCE, hour, "charge limit");
      require(discharge <= battery.maxDischargePowerKw() + TOLERANCE, hour, "discharge limit");
      require(charge <= TOLERANCE || discharge <= TOLERANCE, hour, "simultaneous battery operations");
      require(r.gridImportKwh() <= grid.maxImportPowerKw() + TOLERANCE, hour, "import limit");
      require(r.gridExportKwh() <= grid.maxExportPowerKw() + TOLERANCE, hour, "export limit");
      require(r.gridImportKwh() <= TOLERANCE || r.gridExportKwh() <= TOLERANCE, hour, "simultaneous grid operations");
      require(r.unmetDemandKwh() <= r.demandKwh() + TOLERANCE, hour, "unmet demand limit");
      require(r.curtailedSolarKwh() <= r.solarKwh() + TOLERANCE, hour, "curtailment limit");
      require(discharge <= Math.max(0, r.demandKwh() - r.solarKwh()) + TOLERANCE, hour, "local discharge only");
      require(charge <= TOLERANCE || r.unmetDemandKwh() <= TOLERANCE, hour, "facility priority");
      validateState(r.batteryBefore(), battery, hour);
      validateState(r.batteryAfter(), battery, hour);
      equal(previous, r.batteryBefore().storedEnergyKwh(), hour, "battery continuity");
      double stored = charge * battery.chargingEfficiency();
      double withdrawn = discharge / battery.dischargingEfficiency();
      equal(previous + stored - withdrawn, r.batteryAfter().storedEnergyKwh(), hour, "battery energy balance");
      equal(charge - stored + withdrawn - discharge, r.batteryLossKwh(), hour, "battery losses");
      equal(0, r.balanceResidualKwh(), hour, "electrical bus balance");
      ElectricityTariff tariff = prices.tariffAt(hour);
      equal(r.gridImportKwh() * tariff.purchasePricePerKwh(), r.purchaseCostUsd(), hour, "purchase cost");
      equal(r.gridExportKwh() * tariff.exportPricePerKwh(), r.exportRevenueUsd(), hour, "export revenue");
      previous = r.batteryAfter().storedEnergyKwh();
    }
  }

  /**
   *
   * @param state
   * @param battery
   * @param hour
   */
  private static void validateState(BatteryState state, BatteryConfiguration battery, int hour) {
    double energy = state.storedEnergyKwh();
    require(energy >= battery.minStoredEnergyKwh() - TOLERANCE
        && energy <= battery.maxStoredEnergyKwh() + TOLERANCE, hour, "stored energy limits");
    equal(energy / battery.capacityKwh(), state.stateOfCharge(), hour, "state of charge");
  }

  /**
   *
   * @param expected
   * @param actual
   * @param hour
   * @param name
   */
  private static void equal(double expected, double actual, int hour, String name) {
    require(Double.isFinite(expected) && Double.isFinite(actual)
        && Math.abs(expected - actual) <= TOLERANCE, hour, name);
  }

  /**
   *
   * @param condition
   * @param hour
   * @param name
   */
  private static void require(boolean condition, int hour, String name) {
    if (!condition) {
      throw new IllegalArgumentException("Hour " + hour + ": invalid " + name);
    }
  }
}
