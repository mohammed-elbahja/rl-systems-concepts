package com.pprdsystems.rl.examples.energy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ElectricityGridTest {
  private final ElectricityGrid grid = new ElectricityGrid(new GridConfiguration(150, 50));
  private final ElectricityTariff tariff = new ElectricityTariff(0.18, 0.05);

  @Test void importsAndCalculatesCost() {
    GridOperationResult result = grid.importEnergy(75, 1, tariff);
    assertEquals(75, result.transferredEnergyKwh(), 1e-9);
    assertEquals(13.5, result.netCostUsd(), 1e-9);
    assertEquals(0, result.unfulfilledEnergyKwh(), 1e-9);
  }

  @Test void limitsImportForFractionalDuration() {
    GridOperationResult result = grid.importEnergy(100, 0.5, tariff);
    assertEquals(75, result.transferredEnergyKwh(), 1e-9);
    assertEquals(25, result.unfulfilledEnergyKwh(), 1e-9);
    assertEquals(13.5, result.costUsd(), 1e-9);
  }

  @Test void exportsAndLimitsRevenue() {
    GridOperationResult result = grid.exportEnergy(80, 1, tariff);
    assertEquals(50, result.transferredEnergyKwh(), 1e-9);
    assertEquals(30, result.unfulfilledEnergyKwh(), 1e-9);
    assertEquals(2.5, result.revenueUsd(), 1e-9);
    assertEquals(-2.5, result.netCostUsd(), 1e-9);
  }

  @Test void zeroCapacityAndZeroRequest() {
    assertEquals(0, new ElectricityGrid(new GridConfiguration(0, 0))
        .importEnergy(10, 1, tariff).transferredEnergyKwh(), 1e-9);
    assertEquals(0, grid.exportEnergy(0, 1, tariff).revenueUsd(), 1e-9);
  }

  @Test void rejectsInvalidInputs() {
    assertThrows(IllegalArgumentException.class, () -> new GridConfiguration(-1, 50));
    assertThrows(IllegalArgumentException.class, () -> new ElectricityTariff(Double.NaN, 0));
    assertThrows(IllegalArgumentException.class, () -> grid.importEnergy(-1, 1, tariff));
    assertThrows(IllegalArgumentException.class, () -> grid.exportEnergy(1, 0, tariff));
    assertThrows(IllegalArgumentException.class, () -> grid.importEnergy(Double.POSITIVE_INFINITY, 1, tariff));
  }
}
