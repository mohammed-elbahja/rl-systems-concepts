package com.pprdsystems.rl.examples.energy;

import java.util.Objects;

/**
 * Simplified solar installation with nominal AC output power.
 *
 * @param ratedPowerKw
 */
public record SolarInstallation(double ratedPowerKw) {

  /**
   *
   * @param ratedPowerKw
   */
  public SolarInstallation {
    if (!Double.isFinite(ratedPowerKw) || ratedPowerKw < 0) {
      throw new IllegalArgumentException("Rated power must be finite and nonnegative");
    }
  }

  /**
   *
   * @param hour
   * @param generationFactor
   * @return
   */
  public HourlySolarGeneration generationAt(int hour, double generationFactor) {
    return new HourlySolarGeneration(hour, generationFactor, ratedPowerKw * generationFactor);
  }

  /**
   *
   * @param profile
   * @return
   */
  public double dailyGenerationKwh(SolarGenerationProfile profile) {
    Objects.requireNonNull(profile, "profile");
    double total = 0.0;
    for (int hour = 0; hour < 24; hour++) {
      total += generationAt(hour, profile.generationFactorAt(hour)).energyKwh();
    }
    return total;
  }
}
