package com.pprdsystems.rl.examples.energy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IntegratedEnergySimulationTest {
  private static final double EPS = 1e-9;

  private IntegratedEnergySimulation simulation(double importLimit, double exportLimit) {
    return new IntegratedEnergySimulation(new IndustrialFacility(20, 100),
        new SolarInstallation(80), new BatteryConfiguration(200, 100, 50, 50,
        0.95, 0.95, 0.10, 0.90), new GridConfiguration(importLimit, exportLimit));
  }

  @Test
  void integratesAllResourcesAndPreservesState() {
    double[] requests = new double[24];
    requests[2] = 50;
    requests[12] = 10;
    requests[16] = -50;
    var sim = simulation(150, 50);
    var rows = sim.runDay(ProductionSchedule.exampleDay(), SolarGenerationProfile.exampleSunnyDay(),
        ElectricityPriceSchedule.exampleDay(), requests);
    assertEquals(24, rows.size());
    assertEquals(70, rows.get(2).gridImportKwh(), EPS);
    assertEquals(147.5, rows.get(2).batteryAfter().storedEnergyKwh(), EPS);
    assertEquals(157, rows.get(12).batteryAfter().storedEnergyKwh(), EPS);
    assertEquals(50, rows.get(16).batteryDischargeKwh(), EPS);
    assertEquals(15, rows.get(16).gridImportKwh(), EPS);
    for (int i = 0; i < rows.size(); i++) {
      var row = rows.get(i);
      assertEquals(0, row.balanceResidualKwh(), EPS);
      assertEquals(row.batteryChargeKwh() - row.batteryDischargeKwh() - row.batteryLossKwh(),
          row.batteryAfter().storedEnergyKwh() - row.batteryBefore().storedEnergyKwh(), EPS);
      if (i > 0) assertEquals(rows.get(i - 1).batteryAfter(), row.batteryBefore());
    }
    assertEquals(rows, sim.runDay(ProductionSchedule.exampleDay(), SolarGenerationProfile.exampleSunnyDay(),
        ElectricityPriceSchedule.exampleDay(), requests));
  }

  @Test
  void prioritizesLoadAndAccountsForUnmetDemandAndCurtailment() {
    double[] requests = new double[24];
    requests[9] = 50;
    var rows = simulation(60, 4).runDay(ProductionSchedule.exampleDay(),
        SolarGenerationProfile.exampleSunnyDay(), ElectricityPriceSchedule.exampleDay(), requests);
    assertEquals(0, rows.get(9).batteryChargeKwh(), EPS);
    assertEquals(15, rows.get(9).unmetDemandKwh(), EPS);
    assertEquals(4, rows.get(12).gridExportKwh(), EPS);
    assertEquals(6, rows.get(12).curtailedSolarKwh(), EPS);
  }

  @Test
  void rejectsInvalidRequests() {
    assertThrows(IllegalArgumentException.class, () -> simulation(150, 50).runDay(
        ProductionSchedule.exampleDay(), SolarGenerationProfile.exampleSunnyDay(),
        ElectricityPriceSchedule.exampleDay(), new double[23]));
  }
}
