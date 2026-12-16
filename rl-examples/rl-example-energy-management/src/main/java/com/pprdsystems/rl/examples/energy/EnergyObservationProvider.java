package com.pprdsystems.rl.examples.energy;

import java.util.Objects;

/**
 * Read-only projection from an internal state and fixed scenario inputs to an
 * observation. This component does not execute actions, advance time or mutate
 * the battery.
 */
public final class EnergyObservationProvider {
  private static final double SOC_TOLERANCE = 1e-9;

  private final IndustrialFacility facility;
  private final ProductionSchedule production;
  private final SolarInstallation solar;
  private final SolarGenerationProfile generation;
  private final BatteryConfiguration battery;
  private final ElectricityPriceSchedule prices;

  /**
   * Creates a provider for a particular deterministic operating scenario.
   *
   * @param facility facility demand model
   * @param production hourly production schedule
   * @param solar solar generation model
   * @param generation hourly solar generation profile
   * @param battery battery configuration and operating limits
   * @param prices hourly electricity tariff schedule
   */
  public EnergyObservationProvider(IndustrialFacility facility, ProductionSchedule production,
      SolarInstallation solar, SolarGenerationProfile generation,
      BatteryConfiguration battery, ElectricityPriceSchedule prices) {
    this.facility = Objects.requireNonNull(facility, "facility");
    this.production = Objects.requireNonNull(production, "production");
    this.solar = Objects.requireNonNull(solar, "solar");
    this.generation = Objects.requireNonNull(generation, "generation");
    this.battery = Objects.requireNonNull(battery, "battery");
    this.prices = Objects.requireNonNull(prices, "prices");
  }

  /**
   * Constructs the initial decision state without starting or resetting a simulation.
   *
   * @return hour zero with the configured initial battery energy
   */
  public EnergyEnvironmentState initialState() {
    double stored = battery.initialStoredEnergyKwh();
    return new EnergyEnvironmentState(0, new BatteryState(stored, stored / battery.capacityKwh()));
  }

  /**
   * Reads the current hour's observations without exposing the outcome of an action.
   * In this deterministic exercise, the current hour's demand and available solar
   * energy are assumed known at decision time.
   *
   * @param state current internal state, with the pre-operation battery snapshot
   * @return immutable observation for that hour
   * @throws IllegalArgumentException if the battery snapshot violates its configuration
   */
  public EnergyObservation observe(EnergyEnvironmentState state) {
    Objects.requireNonNull(state, "state");
    int hour = state.hour();
    BatteryState snapshot = state.batteryState();
    double stored = snapshot.storedEnergyKwh();
    double expectedSoc = stored / battery.capacityKwh();
    if (stored < battery.minStoredEnergyKwh() || stored > battery.maxStoredEnergyKwh()
        || Math.abs(snapshot.stateOfCharge() - expectedSoc) > SOC_TOLERANCE) {
      throw new IllegalArgumentException("Battery snapshot is inconsistent with configuration");
    }

    HourlyDemand demand = facility.demandAt(hour, production.utilizationAt(hour));
    HourlySolarGeneration solarGeneration = solar.generationAt(hour,
        generation.generationFactorAt(hour));
    ElectricityTariff tariff = prices.tariffAt(hour);
    return new EnergyObservation(hour, demand.energyKwh(), solarGeneration.energyKwh(),
        stored, expectedSoc, tariff.purchasePricePerKwh(), tariff.exportPricePerKwh());
  }
}
