package com.pprdsystems.rl.examples.energy;

import java.util.Objects;

/**
 * Internal state at the beginning of an active one-hour decision interval.
 * The scenario's fixed demand, solar and tariff profiles are held separately.
 *
 * @param hour current hour of the day (0 through 23)
 * @param batteryState immutable battery snapshot before any operation in this hour
 */
public record EnergyEnvironmentState(int hour, BatteryState batteryState) {

  /** Validates the hour and basic numerical validity of the snapshot. */
  public EnergyEnvironmentState {
    if (hour < 0 || hour >= 24) {
      throw new IllegalArgumentException("Hour must be between 0 and 23");
    }
    Objects.requireNonNull(batteryState, "batteryState");
    if (!Double.isFinite(batteryState.storedEnergyKwh())
        || batteryState.storedEnergyKwh() < 0
        || !Double.isFinite(batteryState.stateOfCharge())
        || batteryState.stateOfCharge() < 0 || batteryState.stateOfCharge() > 1) {
      throw new IllegalArgumentException("Invalid battery snapshot");
    }
  }
}
