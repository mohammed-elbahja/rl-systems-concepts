package com.pprdsystems.rl.examples.energy;

/**
 * Average AC generation power and energy for one simulated hour.
 *
 * @param hour
 * @param generationFactor
 * @param averagePowerKw
 */
public record HourlySolarGeneration(int hour, double generationFactor, double averagePowerKw) {
  private static final double DURATION_HOURS = 1.0;

  /**
   *
   * @param hour
   * @param generationFactor
   * @param averagePowerKw
   */
  public HourlySolarGeneration {
    if (hour < 0 || hour >= 24) {
      throw new IllegalArgumentException("Hour must be between 0 and 23");
    }
    if (!Double.isFinite(generationFactor) || generationFactor < 0 || generationFactor > 1) {
      throw new IllegalArgumentException("Generation factor must be between 0 and 1");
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
    return averagePowerKw * DURATION_HOURS;
  }
}
