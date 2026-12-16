package com.pprdsystems.rl.examples.energy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Validates state and pre-decision observations against the existing M001 simulation.
 */
class EnergyObservationProviderTest {
  private static final double EPS = 1e-9;
  private final EnergyObservationProvider provider = new EnergyObservationProvider(
      new IndustrialFacility(20, 100), ProductionSchedule.exampleDay(),
      new SolarInstallation(80), SolarGenerationProfile.exampleSunnyDay(),
      new BatteryConfiguration(200, 100, 50, 50, 0.95, 0.95, 0.1, 0.9),
      ElectricityPriceSchedule.exampleDay());

  /**
   * The initial observation uses the configured pre-operation battery and midnight tariff.
   */
  @Test
  void observesInitialState() {
    EnergyEnvironmentState state = provider.initialState();
    assertEquals(new BatteryState(100, 0.5), state.batteryState());
    EnergyObservation observation = provider.observe(state);
    assertEquals(0, observation.hour());
    assertEquals(20, observation.demandKwh(), EPS);
    assertEquals(0, observation.solarKwh(), EPS);
    assertEquals(100, observation.storedEnergyKwh(), EPS);
    assertEquals(0.5, observation.stateOfCharge(), EPS);
    assertEquals(0.08, observation.purchasePricePerKwh(), EPS);
    assertEquals(0.05, observation.exportPricePerKwh(), EPS);
    assertEquals(20, observation.deficitKwh(), EPS);
    assertEquals(0, observation.surplusKwh(), EPS);
  }

  /**
   * The noon observation exposes surplus solar, without executing a battery action.
   */
  @Test
  void observesNoonSurplus() {
    EnergyObservation observation = provider.observe(new EnergyEnvironmentState(
        12, new BatteryState(147.5, 0.7375)));
    assertEquals(70, observation.demandKwh(), EPS);
    assertEquals(80, observation.solarKwh(), EPS);
    assertEquals(-10, observation.netDemandKwh(), EPS);
    assertEquals(0, observation.deficitKwh(), EPS);
    assertEquals(10, observation.surplusKwh(), EPS);
    assertEquals(147.5, observation.storedEnergyKwh(), EPS);
    assertEquals(0.12, observation.purchasePricePerKwh(), EPS);
  }

  /**
   * Observations use the start-of-hour battery state, never the action's outcome.
   */
  @Test
  void matchesValidatedManualScenarioBeforeEachAction() {
    var rows = new CompleteEnergyScenario().run(CompleteEnergyScenario.Strategy.MANUAL).hours();
    for (HourlyEnergyBalance row : rows) {
      var state = new EnergyEnvironmentState(row.hour(), row.batteryBefore());
      var observation = provider.observe(state);
      assertEquals(row.demandKwh(), observation.demandKwh(), EPS);
      assertEquals(row.solarKwh(), observation.solarKwh(), EPS);
      assertEquals(row.batteryBefore().storedEnergyKwh(), observation.storedEnergyKwh(), EPS);
      assertEquals(row.batteryBefore().stateOfCharge(), observation.stateOfCharge(), EPS);
      assertEquals(ElectricityPriceSchedule.exampleDay().tariffAt(row.hour())
          .purchasePricePerKwh(), observation.purchasePricePerKwh(), EPS);
    }
    var row = rows.get(16);
    var observation = provider.observe(new EnergyEnvironmentState(16, row.batteryBefore()));
    assertEquals(157, observation.storedEnergyKwh(), EPS);
    assertEquals(95, observation.demandKwh(), EPS);
    assertEquals(30, observation.solarKwh(), EPS);
    assertEquals(65, observation.deficitKwh(), EPS);
    assertEquals(0.30, observation.purchasePricePerKwh(), EPS);
  }

  /**
   * Observing the same state is deterministic and leaves it unchanged.
   */
  @Test
  void repeatedObservationsDoNotMutateState() {
    var state = provider.initialState();
    assertEquals(provider.observe(state), provider.observe(state));
    assertEquals(new BatteryState(100, 0.5), state.batteryState());
    assertEquals(state, provider.initialState());
  }

  /**
   * Invalid hours, snapshots and inconsistent battery limits are rejected.
   */
  @Test
  void rejectsInvalidStates() {
    assertThrows(IllegalArgumentException.class,
        () -> new EnergyEnvironmentState(-1, new BatteryState(100, 0.5)));
    assertThrows(IllegalArgumentException.class,
        () -> new EnergyEnvironmentState(24, new BatteryState(100, 0.5)));
    assertThrows(IllegalArgumentException.class,
        () -> new EnergyEnvironmentState(0, new BatteryState(Double.NaN, 0.5)));
    assertThrows(IllegalArgumentException.class,
        () -> provider.observe(new EnergyEnvironmentState(0, new BatteryState(10, 0.05))));
    assertThrows(IllegalArgumentException.class,
        () -> provider.observe(new EnergyEnvironmentState(0, new BatteryState(190, 0.95))));
    assertThrows(IllegalArgumentException.class,
        () -> provider.observe(new EnergyEnvironmentState(0, new BatteryState(100, 0.4))));
  }

  /**
   * The configured minimum and maximum stored-energy states are valid observations.
   */
  @Test
  void acceptsBatteryOperatingBoundaries() {
    assertEquals(0.1, provider.observe(new EnergyEnvironmentState(23,
        new BatteryState(20, 0.1))).stateOfCharge(), EPS);
    assertEquals(0.9, provider.observe(new EnergyEnvironmentState(0,
        new BatteryState(180, 0.9))).stateOfCharge(), EPS);
  }

  /**
   * A standalone observation cannot represent invalid physical quantities.
   */
  @Test
  void rejectsInvalidObservationValues() {
    assertThrows(IllegalArgumentException.class,
        () -> new EnergyObservation(0, -1, 0, 100, 0.5, 0.08, 0.05));
    assertThrows(IllegalArgumentException.class,
        () -> new EnergyObservation(0, 20, Double.POSITIVE_INFINITY, 100, 0.5, 0.08, 0.05));
    assertThrows(IllegalArgumentException.class,
        () -> new EnergyObservation(0, 20, 0, 100, 1.01, 0.08, 0.05));
  }
}
