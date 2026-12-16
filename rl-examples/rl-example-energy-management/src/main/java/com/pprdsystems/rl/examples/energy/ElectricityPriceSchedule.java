package com.pprdsystems.rl.examples.energy;

import java.util.List;

/**
 * Immutable synthetic 24-hour tariff schedule.
 */
public final class ElectricityPriceSchedule {
  private final List<ElectricityTariff> tariffs;

  /**
   *
   * @param tariffs
   */
  public ElectricityPriceSchedule(List<ElectricityTariff> tariffs) {
    this.tariffs = List.copyOf(tariffs);
    if (this.tariffs.size() != 24) {
      throw new IllegalArgumentException("Exactly 24 hourly tariffs are required");
    }
  }

  /**
   *
   * @param hour
   * @return
   */
  public ElectricityTariff tariffAt(int hour) {
    if (hour < 0 || hour >= 24) {
      throw new IllegalArgumentException("Hour must be between 0 and 23");
    }
    return tariffs.get(hour);
  }

  /**
   *
   * @return
   */
  public static ElectricityPriceSchedule exampleDay() {
    java.util.ArrayList<ElectricityTariff> tariffs = new java.util.ArrayList<>(24);
    for (int hour = 0; hour < 24; hour++) {
      double price = hour < 6 ? 0.08 : hour < 10 ? 0.18
          : hour < 16 ? 0.12 : hour < 21 ? 0.30 : 0.10;
      tariffs.add(new ElectricityTariff(price, 0.05));
    }
    return new ElectricityPriceSchedule(tariffs);
  }
}
