package com.pprdsystems.rl.examples.energy;

/**
 *
 * @param capacityKwh
 * @param initialStoredEnergyKwh
 * @param maxChargePowerKw
 * @param maxDischargePowerKw
 * @param chargingEfficiency
 * @param dischargingEfficiency
 * @param minStateOfCharge
 * @param maxStateOfCharge
 */
public record BatteryConfiguration(
    double capacityKwh,
    double initialStoredEnergyKwh,
    double maxChargePowerKw,
    double maxDischargePowerKw,
    double chargingEfficiency,
    double dischargingEfficiency,
    double minStateOfCharge,
    double maxStateOfCharge) {

  public BatteryConfiguration {
    positive(capacityKwh, "capacityKwh");
    positive(maxChargePowerKw, "maxChargePowerKw");
    positive(maxDischargePowerKw, "maxDischargePowerKw");
    fraction(chargingEfficiency, "chargingEfficiency");
    fraction(dischargingEfficiency, "dischargingEfficiency");
    fraction(minStateOfCharge, "minStateOfCharge");
    fraction(maxStateOfCharge, "maxStateOfCharge");
    if (chargingEfficiency == 0 || dischargingEfficiency == 0
        || minStateOfCharge >= maxStateOfCharge) {
      throw new IllegalArgumentException("Invalid efficiency or SoC limits");
    }
    if (!Double.isFinite(initialStoredEnergyKwh)
        || initialStoredEnergyKwh < capacityKwh * minStateOfCharge
        || initialStoredEnergyKwh > capacityKwh * maxStateOfCharge) {
      throw new IllegalArgumentException("Initial energy outside operating limits");
    }
  }

  /**
   *
   * @return
   */
  public double minStoredEnergyKwh() {
    return capacityKwh * minStateOfCharge;
  }

  /**
   *
   * @return
   */
  public double maxStoredEnergyKwh() {
    return capacityKwh * maxStateOfCharge;
  }

  /**
   *
   * @param value
   * @param name
   */
  private static void positive(double value, String name) {
    if (!Double.isFinite(value) || value <= 0) {
      throw new IllegalArgumentException(name + " must be finite and positive");
    }
  }

  /**
   *
   * @param value
   * @param name
   */
  private static void fraction(double value, String name) {
    if (!Double.isFinite(value) || value < 0 || value > 1) {
      throw new IllegalArgumentException(name + " must be in [0, 1]");
    }
  }
}
