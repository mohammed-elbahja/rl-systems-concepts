package com.pprdsystems.rl.examples.energy;

import java.util.Objects;

/**
 * Immutable hourly fraction of nominal AC generation power.
 */
public final class SolarGenerationProfile {
  private final double[] generationFactors;

  /**
   *
   * @param generationFactors
   */
  public SolarGenerationProfile(double[] generationFactors) {
    Objects.requireNonNull(generationFactors, "generationFactors");
    if (generationFactors.length != 24) {
      throw new IllegalArgumentException("Exactly 24 hourly values are required");
    }
    this.generationFactors = generationFactors.clone();
    for (double factor : this.generationFactors) {
      if (!Double.isFinite(factor) || factor < 0 || factor > 1) {
        throw new IllegalArgumentException("Generation factor must be between 0 and 1");
      }
    }
  }

  /**
   *
   * @param hour
   * @return
   */
  public double generationFactorAt(int hour) {
    if (hour < 0 || hour >= 24) {
      throw new IllegalArgumentException("Hour must be between 0 and 23");
    }
    return generationFactors[hour];
  }

  /**
   *
   * @return
   */
  public static SolarGenerationProfile exampleSunnyDay() {
    return new SolarGenerationProfile(new double[]{
        0, 0, 0, 0, 0, 0, 0.0625, 0.1875,
        0.375, 0.5625, 0.75, 0.9, 1, 0.9375, 0.8125, 0.625,
        0.375, 0.1875, 0.0625, 0, 0, 0, 0, 0
    });
  }
}
