package com.pprdsystems.rl.examples.energy;

import java.util.Locale;

/**
 *  simplified, deterministic computational model of an industrial energy management system.
 *  a manually specified operating strategy. not an intelligent or optimized strategy yet.
 */
public class ManualDeterministicComputationalModel {

  /**
   *
   * @param args
   */
  public static void manualDeterministicComputationalModel(String[] args) {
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
    System.out.println("\n=== Independent Grid Demonstration ===");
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
    IntegratedEnergySimulation simulation = new IntegratedEnergySimulation(facility, solar,
        new BatteryConfiguration(200.0, 100.0, 50.0, 50.0, 0.95, 0.95, 0.10, 0.90),
        new GridConfiguration(150.0, 50.0));
    double[] requests = new double[24];
    requests[2] = 50.0;
    requests[12] = 10.0;
    requests[16] = -50.0;
    requests[17] = -50.0;
    requests[18] = -40.0;
    var results = simulation.runDay(schedule, profile, ElectricityPriceSchedule.exampleDay(), requests);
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
  }
}
