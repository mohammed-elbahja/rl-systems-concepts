package com.pprdsystems.rl.examples.energy;

import java.util.List;

/**
 * Reproducible end-to-end scenario using the validated M001 models.
 */
public final class CompleteEnergyScenario {
  public enum Strategy { IDLE, MANUAL }

  /**
   *
   * @param strategy
   * @param hours
   * @param summary
   */
  public record Result(Strategy strategy, List<HourlyEnergyBalance> hours,
      DailyEnergySummary summary) {
    public Result {
      hours = List.copyOf(hours);
    }
  }

  /**
   *
   * @param strategy
   * @return
   */
  public Result run(Strategy strategy) {
    java.util.Objects.requireNonNull(strategy, "strategy");
    BatteryConfiguration battery = new BatteryConfiguration(
        200.0, 100.0, 50.0, 50.0, 0.95, 0.95, 0.10, 0.90);
    GridConfiguration grid = new GridConfiguration(150.0, 50.0);
    ElectricityPriceSchedule prices = ElectricityPriceSchedule.exampleDay();
    IntegratedEnergySimulation simulation = new IntegratedEnergySimulation(
        new IndustrialFacility(20.0, 100.0), new SolarInstallation(80.0), battery, grid);
    double[] requests = new double[24];
    if (strategy == Strategy.MANUAL) {
      requests[2] = 50.0;
      requests[12] = 10.0;
      requests[16] = -50.0;
      requests[17] = -50.0;
      requests[18] = -40.0;
    }
    List<HourlyEnergyBalance> hours = simulation.runDay(ProductionSchedule.exampleDay(),
        SolarGenerationProfile.exampleSunnyDay(), prices, requests);
    DailyEnergySummary summary = DailyEnergySummary.fromValidatedDay(hours, battery, grid, prices);
    return new Result(strategy, hours, summary);
  }
}
