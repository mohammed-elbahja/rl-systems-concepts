package com.pprdsystems.rl.examples.energy;

/**
 * Average power and energy for one simulated hour.
 *
 * @param hour
 * @param utilization
 * @param averagePowerKw
 */
public record HourlyDemand(int hour, double utilization, double averagePowerKw) {
  /**
   *
   * @param hour
   * @param utilization
   * @param averagePowerKw
   */
  public HourlyDemand {
    if (hour < 0 || hour >= 24) {
      throw new IllegalArgumentException("Hour must be between 0 and 23");
    }
    if (!Double.isFinite(utilization) || utilization < 0 || utilization > 1) {
      throw new IllegalArgumentException("Utilization must be between 0 and 1");
    }
    if (!Double.isFinite(averagePowerKw) || averagePowerKw < 0) {
      throw new IllegalArgumentException("Power must be finite and nonnegative");
    }
  }

  /**
   *
   * @return
   */
  public double energyKwh() {
    return averagePowerKw * 1.0; // One-hour interval.
  }
}
