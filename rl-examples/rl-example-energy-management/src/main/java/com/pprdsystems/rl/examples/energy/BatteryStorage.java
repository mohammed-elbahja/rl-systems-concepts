package com.pprdsystems.rl.examples.energy;

import java.util.Objects;

/**
 * Mutable battery model for sequential simulation. Not thread-safe.
 */
public final class BatteryStorage {
  private final BatteryConfiguration configuration;
  private double storedEnergyKwh;

  /**
   *
   * @param configuration
   */
  public BatteryStorage(BatteryConfiguration configuration) {
    this.configuration = Objects.requireNonNull(configuration);
    this.storedEnergyKwh = configuration.initialStoredEnergyKwh();
  }

  /**
   *
   * @return
   */
  public BatteryState state() {
    return new BatteryState(storedEnergyKwh,
        storedEnergyKwh / configuration.capacityKwh());
  }

  /**
   * Requested energy is external input; power limit is measured at the bus.
   *
   * @param requestedEnergyKwh
   * @param durationHours
   * @return
   */
  public BatteryOperationResult charge(double requestedEnergyKwh, double durationHours) {
    validate(requestedEnergyKwh, durationHours);
    BatteryState before = state();
    double room = configuration.maxStoredEnergyKwh() - storedEnergyKwh;
    double input = Math.min(requestedEnergyKwh,
        Math.min(configuration.maxChargePowerKw() * durationHours,
            room / configuration.chargingEfficiency()));
    double output = input * configuration.chargingEfficiency();
    storedEnergyKwh = Math.min(configuration.maxStoredEnergyKwh(), storedEnergyKwh + output);
    return new BatteryOperationResult(BatteryOperationResult.Operation.CHARGE,
        requestedEnergyKwh, input, output, input - output, before, state());
  }

  /**
   * Requested energy is delivered output; power limit is measured at the bus.
   *
   * @param requestedEnergyKwh
   * @param durationHours
   * @return
   */
  public BatteryOperationResult discharge(double requestedEnergyKwh, double durationHours) {
    validate(requestedEnergyKwh, durationHours);
    BatteryState before = state();
    double available = storedEnergyKwh - configuration.minStoredEnergyKwh();
    double output = Math.min(requestedEnergyKwh,
        Math.min(configuration.maxDischargePowerKw() * durationHours,
            available * configuration.dischargingEfficiency()));
    double input = output / configuration.dischargingEfficiency();
    storedEnergyKwh = Math.max(configuration.minStoredEnergyKwh(), storedEnergyKwh - input);
    return new BatteryOperationResult(BatteryOperationResult.Operation.DISCHARGE,
        requestedEnergyKwh, input, output, input - output, before, state());
  }

  /**
   *
   * @param energy
   * @param duration
   */
  private static void validate(double energy, double duration) {
    if (!Double.isFinite(energy) || energy < 0
        || !Double.isFinite(duration) || duration <= 0) {
      throw new IllegalArgumentException("Energy must be nonnegative and duration positive; both finite");
    }
  }
}
