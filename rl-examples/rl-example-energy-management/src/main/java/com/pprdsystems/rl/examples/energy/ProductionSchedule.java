package com.pprdsystems.rl.examples.energy;

import java.util.Objects;

/**
 * Represents the factory's planned production activity throughout the day.
 * Immutable 24-hour production utilization profile.
 */
public final class ProductionSchedule {
  private final double[] utilization;

  /**
   *
   * @param utilization
   */
  public ProductionSchedule(double[] utilization) {
    Objects.requireNonNull(utilization, "utilization");

    if (utilization.length != 24) {
      throw new IllegalArgumentException("Exactly 24 hourly values are required");
    }

    this.utilization = utilization.clone();

    for (double value : this.utilization) {
      if (!Double.isFinite(value) || value < 0 || value > 1) {
        throw new IllegalArgumentException("Utilization must be between 0 and 1");
      }
    }
  }

  /**
   *
   * @param hour
   * @return
   */
  public double utilizationAt(int hour) {
    if (hour < 0 || hour >= 24) {
      throw new IllegalArgumentException("Hour must be between 0 and 23");
    }

    return utilization[hour];
  }

  /**
   * a production schedule containing 24 numbers because there are 24 hours in a day.
   *
   * @return
   */
  public static ProductionSchedule exampleDay() {
    return new ProductionSchedule(new double[]{
        0, 0, 0, 0, 0, 0, 0.25, 0.50,
        0.75, 1, 1, 1, 0.50, 1, 1, 1,
        0.75, 0.50, 0.25, 0, 0, 0, 0, 0
    });
  }
}
