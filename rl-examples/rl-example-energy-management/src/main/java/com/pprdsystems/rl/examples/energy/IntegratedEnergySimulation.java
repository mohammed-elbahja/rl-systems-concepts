package com.pprdsystems.rl.examples.energy;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Sequential deterministic simulation. Each run starts with a fresh battery.
 */
public final class IntegratedEnergySimulation {
  private static final double DURATION_HOURS = 1.0;
  private final IndustrialFacility facility;
  private final SolarInstallation solar;
  private final BatteryConfiguration batteryConfiguration;
  private final GridConfiguration gridConfiguration;

  /**
   *
   * @param facility
   * @param solar
   * @param batteryConfiguration
   * @param gridConfiguration
   */
  public IntegratedEnergySimulation(IndustrialFacility facility, SolarInstallation solar,
      BatteryConfiguration batteryConfiguration, GridConfiguration gridConfiguration) {
    this.facility = Objects.requireNonNull(facility);
    this.solar = Objects.requireNonNull(solar);
    this.batteryConfiguration = Objects.requireNonNull(batteryConfiguration);
    this.gridConfiguration = Objects.requireNonNull(gridConfiguration);
  }

  /**
   * Positive requests charge, negative requests discharge, zero leaves battery idle.
   *
   * @param production
   * @param generation
   * @param prices
   * @param batteryRequestsKwh
   * @return
   */
  public List<HourlyEnergyBalance> runDay(ProductionSchedule production,
      SolarGenerationProfile generation, ElectricityPriceSchedule prices,
      double[] batteryRequestsKwh) {
    Objects.requireNonNull(production);
    Objects.requireNonNull(generation);
    Objects.requireNonNull(prices);
    double[] requests = batteryRequestsKwh.clone();
    if (requests.length != 24) {
      throw new IllegalArgumentException("Exactly 24 battery requests are required");
    }
    for (double request : requests) {
      if (!Double.isFinite(request)) {
        throw new IllegalArgumentException("Battery requests must be finite");
      }
    }
    BatteryStorage battery = new BatteryStorage(batteryConfiguration);
    ElectricityGrid grid = new ElectricityGrid(gridConfiguration);
    List<HourlyEnergyBalance> results = new ArrayList<>(24);
    for (int hour = 0; hour < 24; hour++) {
      double demand = facility.demandAt(hour, production.utilizationAt(hour)).energyKwh();
      double availableSolar = solar.generationAt(hour, generation.generationFactorAt(hour)).energyKwh();
      double deficit = Math.max(0.0, demand - availableSolar);
      double surplus = Math.max(0.0, availableSolar - demand);
      double request = requests[hour];
      BatteryState before = battery.state();
      double charge = 0.0;
      double discharge = 0.0;
      double loss = 0.0;
      if (request > 0.0) {
        // Reserve grid capacity for facility demand before charging.
        double gridHeadroom = Math.max(0.0,
            gridConfiguration.maxImportPowerKw() * DURATION_HOURS - deficit);
        BatteryOperationResult operation = battery.charge(
            Math.min(request, surplus + gridHeadroom), DURATION_HOURS);
        charge = operation.inputEnergyKwh();
        loss = operation.energyLossKwh();
      } else if (request < 0.0) {
        // Battery serves local demand only; no battery-to-grid export.
        BatteryOperationResult operation = battery.discharge(
            Math.min(-request, deficit), DURATION_HOURS);
        discharge = operation.outputEnergyKwh();
        loss = operation.energyLossKwh();
      }
      double netDemand = demand - availableSolar + charge - discharge;
      ElectricityTariff tariff = prices.tariffAt(hour);
      GridOperationResult imported = grid.importEnergy(Math.max(0.0, netDemand),
          DURATION_HOURS, tariff);
      GridOperationResult exported = grid.exportEnergy(Math.max(0.0, -netDemand),
          DURATION_HOURS, tariff);
      results.add(new HourlyEnergyBalance(hour, demand, availableSolar, request,
          charge, discharge, loss, before, battery.state(), imported.transferredEnergyKwh(),
          exported.transferredEnergyKwh(), imported.unfulfilledEnergyKwh(),
          exported.unfulfilledEnergyKwh(), imported.costUsd(), exported.revenueUsd()));
    }
    return List.copyOf(results);
  }
}
