package com.pprdsystems.rl.examples.energy;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnergyBalanceValidatorTest {
  private final BatteryConfiguration battery = new BatteryConfiguration(200, 100, 50, 50, .95, .95, .1, .9);
  private final GridConfiguration grid = new GridConfiguration(150, 50);
  private final ElectricityPriceSchedule prices = ElectricityPriceSchedule.exampleDay();

  private List<HourlyEnergyBalance> run(GridConfiguration connection, double[] requests) {
    return new IntegratedEnergySimulation(new IndustrialFacility(20, 100),
        new SolarInstallation(80), battery, connection).runDay(ProductionSchedule.exampleDay(),
        SolarGenerationProfile.exampleSunnyDay(), prices, requests);
  }

  @Test void reconcilesDailyEnergyAndCost() {
    double[] requests = new double[24];
    requests[2] = 50; requests[12] = 10; requests[16] = -50;
    requests[17] = -50; requests[18] = -40;
    DailyEnergySummary s = DailyEnergySummary.fromValidatedDay(run(grid, requests), battery, grid, prices);
    assertEquals(1430, s.demandKwh(), 1e-8);
    assertEquals(547, s.solarKwh(), 1e-8);
    assertEquals(812.85, s.importKwh(), 1e-8);
    assertEquals(9.85, s.lossKwh(), 1e-8);
    assertEquals(20, s.finalStoredKwh(), 1e-8);
    assertEquals(116.22, s.netCostUsd(), .005);
    assertEquals(0, s.systemResidualKwh(), 1e-8);
  }

  @Test void reconcilesUnmetDemandAndCurtailment() {
    GridConfiguration disconnected = new GridConfiguration(0, 0);
    DailyEnergySummary s = DailyEnergySummary.fromValidatedDay(run(disconnected, new double[24]), battery, disconnected, prices);
    assertEquals(893, s.unmetKwh(), 1e-8);
    assertEquals(10, s.curtailedKwh(), 1e-8);
    assertEquals(0, s.systemResidualKwh(), 1e-8);
  }

  @Test void reconcilesExportRevenue() {
    DailyEnergySummary s = DailyEnergySummary.fromValidatedDay(run(grid, new double[24]), battery, grid, prices);
    assertEquals(10, s.exportKwh(), 1e-8);
    assertEquals(.5, s.exportRevenueUsd(), 1e-8);
  }

  @Test void rejectsCorruptedCostAndEnergy() {
    List<HourlyEnergyBalance> rows = new ArrayList<>(run(grid, new double[24]));
    HourlyEnergyBalance r = rows.getFirst();
    rows.set(0, copy(r, r.gridImportKwh(), r.purchaseCostUsd() + 1));
    assertThrows(IllegalArgumentException.class, () -> new EnergyBalanceValidator().validateDay(rows, battery, grid, prices));
    rows.set(0, copy(r, r.gridImportKwh() + 1, r.purchaseCostUsd()));
    assertThrows(IllegalArgumentException.class, () -> new EnergyBalanceValidator().validateDay(rows, battery, grid, prices));
  }

  private HourlyEnergyBalance copy(HourlyEnergyBalance r, double imported, double cost) {
    return new HourlyEnergyBalance(r.hour(), r.demandKwh(), r.solarKwh(), r.requestedBatteryEnergyKwh(),
        r.batteryChargeKwh(), r.batteryDischargeKwh(), r.batteryLossKwh(), r.batteryBefore(), r.batteryAfter(),
        imported, r.gridExportKwh(), r.unmetDemandKwh(), r.curtailedSolarKwh(), cost, r.exportRevenueUsd());
  }
}
