package com.pprdsystems.rl.examples.energy;

import java.util.Locale;

public final class EnergyManagementApplication {
  private EnergyManagementApplication() {
  }

  public static String status() {
    return "Energy management system initialized";
  }

  public static void main(String[] args) {
    IndustrialFacility facility = new IndustrialFacility(20.0, 100.0);
    ProductionSchedule schedule = ProductionSchedule.exampleDay();

    SolarInstallation solar = new SolarInstallation(80.0);
    SolarGenerationProfile profile = SolarGenerationProfile.exampleSunnyDay();

    double totalDeficitKwh = 0.0;
    double totalSurplusKwh = 0.0;

    System.out.println("=== Solar Energy Generation ===");
    System.out.printf("%-6s %8s %12s %12s %12s %12s%n", "Hour", "Util (%)", "Demand(kWh)", "Solar(kWh)", "Deficit(kWh)", "Surplus(kWh)");

    for (int hour = 0; hour < 24; hour++) {
      HourlyDemand demand = facility.demandAt(hour, schedule.utilizationAt(hour));
      HourlySolarGeneration generation = solar.generationAt(hour, profile.generationFactorAt(hour));

      double netDemandKwh = demand.energyKwh() - generation.energyKwh();
      double deficitKwh = Math.max(0.0, netDemandKwh);
      double surplusKwh = Math.max(0.0, -netDemandKwh);

      totalDeficitKwh += deficitKwh;
      totalSurplusKwh += surplusKwh;

      System.out.printf(Locale.ROOT, "%02d:00  %8.0f %12.2f %12.2f %12.2f %12.2f%n",
          hour, demand.utilization() * 100,
          demand.energyKwh(),
          generation.energyKwh(),
          deficitKwh, surplusKwh);
    }

    System.out.printf(Locale.ROOT, "Daily energy demand: %.2f kWh%n", facility.dailyDemandKwh(schedule));
    System.out.printf(Locale.ROOT, "Daily solar generation: %.2f kWh%n", solar.dailyGenerationKwh(profile));
    System.out.printf(Locale.ROOT, "Daily energy deficit: %.2f kWh%n", totalDeficitKwh);
    System.out.printf(Locale.ROOT, "Daily energy surplus: %.2f kWh%n", totalSurplusKwh);
    demonstrateBattery();
    demonstrateGrid();
    demonstrateIntegratedSimulation(facility, solar, schedule, profile);
    demonstrateCompleteScenario();
    demonstrateObservations(facility, solar, schedule, profile);
  }

  private static void demonstrateBattery() {
    BatteryConfiguration configuration = new BatteryConfiguration(
        200.0, 100.0, 50.0, 50.0, 0.95, 0.95, 0.10, 0.90);
    BatteryStorage battery = new BatteryStorage(configuration);
    System.out.println("\n=== Independent Battery Demonstration ===");
    printOperation(battery.charge(10.0, 1.0));
    printOperation(battery.discharge(40.0, 1.0));
  }

  private static void printOperation(BatteryOperationResult result) {
    System.out.printf(Locale.ROOT,
        "%s: requested=%.2f, input=%.2f, output=%.2f, loss=%.2f kWh%n",
        result.operation(), result.requestedEnergyKwh(), result.inputEnergyKwh(),
        result.outputEnergyKwh(), result.energyLossKwh());
    System.out.printf(Locale.ROOT, "Stored energy: %.2f -> %.2f kWh; SoC: %.2f%%%n",
        result.before().storedEnergyKwh(), result.after().storedEnergyKwh(),
        result.after().stateOfCharge() * 100.0);
  }
  private static void demonstrateGrid() {
    ElectricityGrid grid = new ElectricityGrid(new GridConfiguration(150.0, 50.0));
    ElectricityPriceSchedule prices = ElectricityPriceSchedule.exampleDay();
    System.out.println("\n=== M001.4: Independent Grid Demonstration ===");
    for (int hour : new int[] {2, 9, 12, 18, 22}) {
      printGridOperation(hour, grid.importEnergy(75.0, 1.0, prices.tariffAt(hour)));
    }
    printGridOperation(12, grid.exportEnergy(10.0, 1.0, prices.tariffAt(12)));
    printGridOperation(18, grid.importEnergy(170.0, 1.0, prices.tariffAt(18)));
  }

  private static void printGridOperation(int hour, GridOperationResult result) {
    System.out.printf(Locale.ROOT,
        "%02d:00 %s requested=%.2f transferred=%.2f unfulfilled=%.2f kWh; cost=$%.2f revenue=$%.2f%n",
        hour, result.operation(), result.requestedEnergyKwh(), result.transferredEnergyKwh(),
        result.unfulfilledEnergyKwh(), result.costUsd(), result.revenueUsd());
  }
  private static void demonstrateIntegratedSimulation(IndustrialFacility facility,
      SolarInstallation solar, ProductionSchedule schedule, SolarGenerationProfile profile) {
    BatteryConfiguration battery = new BatteryConfiguration(200.0, 100.0, 50.0, 50.0, 0.95, 0.95, 0.10, 0.90);
    GridConfiguration grid = new GridConfiguration(150.0, 50.0);
    ElectricityPriceSchedule prices = ElectricityPriceSchedule.exampleDay();
    IntegratedEnergySimulation simulation = new IntegratedEnergySimulation(facility, solar, battery, grid);
    double[] requests = new double[24];
    requests[2] = 50.0;
    requests[12] = 10.0;
    requests[16] = -50.0;
    requests[17] = -50.0;
    requests[18] = -40.0;
    var results = simulation.runDay(schedule, profile, prices, requests);
    System.out.println("\n=== Integrated Energy Simulation ===");
    System.out.println("All energy columns in kWh; net cost in USD.");
    System.out.println("Hour   Demand   Solar  Charge Discharge  Import  Export   Stored   Unmet Curtailed  NetCost");
    for (HourlyEnergyBalance row : results) {
      System.out.printf(Locale.ROOT,
          "%02d:00 %8.2f %7.2f %7.2f %9.2f %7.2f %7.2f %8.2f %7.2f %9.2f %8.2f%n",
          row.hour(), row.demandKwh(), row.solarKwh(), row.batteryChargeKwh(),
          row.batteryDischargeKwh(), row.gridImportKwh(), row.gridExportKwh(),
          row.batteryAfter().storedEnergyKwh(), row.unmetDemandKwh(),
          row.curtailedSolarKwh(), row.netCostUsd());
    }
    System.out.printf(Locale.ROOT, "Daily net electricity cost: $%.2f%n",
        results.stream().mapToDouble(HourlyEnergyBalance::netCostUsd).sum());
    DailyEnergySummary summary = DailyEnergySummary.fromValidatedDay(results, battery, grid, prices);
    System.out.println("\n=== Energy and Cost Reconciliation ===");
    System.out.println("Hourly validation: PASS (24 intervals)");
    System.out.printf(Locale.ROOT, "Grid import: %.2f kWh; battery losses: %.2f kWh%n", summary.importKwh(), summary.lossKwh());
    System.out.printf(Locale.ROOT, "System energy residual: %.9f kWh%n", summary.systemResidualKwh());
    System.out.printf(Locale.ROOT, "Purchase cost: $%.2f; export revenue: $%.2f; net cost: $%.2f%n",
        summary.purchaseCostUsd(), summary.exportRevenueUsd(), summary.netCostUsd());
  }
  private static void demonstrateCompleteScenario() {
    CompleteEnergyScenario scenario = new CompleteEnergyScenario();
    System.out.println("\n=== Complete Scenario Comparison ===");
    for (CompleteEnergyScenario.Strategy strategy : CompleteEnergyScenario.Strategy.values()) {
      DailyEnergySummary summary = scenario.run(strategy).summary();
      System.out.printf(Locale.ROOT,
          "%s: import=%.2f export=%.2f loss=%.2f finalStored=%.2f unmet=%.2f netCost=$%.2f%n",
          strategy, summary.importKwh(), summary.exportKwh(), summary.lossKwh(),
          summary.finalStoredKwh(), summary.unmetKwh(), summary.netCostUsd());
    }
    System.out.println("Costs are not directly comparable as savings: final battery energy differs.");
  }
  /**
   * Demonstrates pre-decision observations using validated M001.7 snapshots.
   * The historical manual schedule is only a source of example states, not an RL agent.
   */
  private static void demonstrateObservations(IndustrialFacility facility,
      SolarInstallation solar, ProductionSchedule schedule, SolarGenerationProfile profile) {
    var provider = new EnergyObservationProvider(facility, schedule, solar, profile,
        new BatteryConfiguration(200, 100, 50, 50, 0.95, 0.95, 0.1, 0.9),
        ElectricityPriceSchedule.exampleDay());
    var rows = new CompleteEnergyScenario().run(CompleteEnergyScenario.Strategy.MANUAL).hours();
    System.out.println("\n=== Environment State and Observations ===");
    System.out.println("Pre-decision observations; energy in kWh; prices in USD/kWh.");
    System.out.println("Hour   Demand   Solar  Stored    SoC%  ImportPrice ExportPrice Deficit Surplus");
    printObservation(provider.observe(provider.initialState()));
    for (int hour : new int[] {2, 12, 16, 18, 23}) {
      printObservation(provider.observe(new EnergyEnvironmentState(hour,
          rows.get(hour).batteryBefore())));
    }
  }

  /** Displays a read-only observation without performing a battery operation. */
  private static void printObservation(EnergyObservation o) {
    System.out.printf(Locale.ROOT,
        "%02d:00 %8.2f %7.2f %7.2f %7.2f %12.2f %11.2f %7.2f %7.2f%n",
        o.hour(), o.demandKwh(), o.solarKwh(), o.storedEnergyKwh(),
        o.stateOfCharge() * 100, o.purchasePricePerKwh(), o.exportPricePerKwh(),
        o.deficitKwh(), o.surplusKwh());
  }
}
