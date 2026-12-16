package com.pprdsystems.rl.examples.energy;

import java.util.Objects;

/**
 * Deterministic hourly demand model for a single industrial facility.
 *
 * @param baseLoadKw
 * @param productionLoadKw
 */
public record IndustrialFacility(double baseLoadKw, double productionLoadKw) {

  /**
   *
   * @param baseLoadKw
   * @param productionLoadKw
   */
  public IndustrialFacility {
    if (!Double.isFinite(baseLoadKw) || baseLoadKw < 0
        || !Double.isFinite(productionLoadKw) || productionLoadKw < 0
        || !Double.isFinite(baseLoadKw + productionLoadKw)) {
      throw new IllegalArgumentException("Loads must be finite and nonnegative");
    }
  }

  /**
   *
   * @param hour
   * @param utilization
   * @return
   */
  public HourlyDemand demandAt(int hour, double utilization) {
    return new HourlyDemand(hour, utilization, baseLoadKw + productionLoadKw * utilization);
  }

  /**
   *
   * @param schedule
   * @return
   */
  public double dailyDemandKwh(ProductionSchedule schedule) {
    Objects.requireNonNull(schedule, "schedule");
    double total = 0.0;

    for (int hour = 0; hour < 24; hour++) {
      total += demandAt(hour, schedule.utilizationAt(hour)).energyKwh();
    }

    return total;
  }
}
