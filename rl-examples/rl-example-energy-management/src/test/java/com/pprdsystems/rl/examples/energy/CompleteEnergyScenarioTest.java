package com.pprdsystems.rl.examples.energy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CompleteEnergyScenarioTest {
  private static final double EPS = 1e-8;

  @Test void idleScenarioPreservesBatteryAndExportsSurplus() {
    var result = new CompleteEnergyScenario().run(CompleteEnergyScenario.Strategy.IDLE);
    var summary = result.summary();
    assertEquals(24, result.hours().size());
    assertEquals(1430.0, summary.demandKwh(), EPS);
    assertEquals(547.0, summary.solarKwh(), EPS);
    assertEquals(893.0, summary.importKwh(), EPS);
    assertEquals(10.0, summary.exportKwh(), EPS);
    assertEquals(100.0, summary.finalStoredKwh(), EPS);
    assertEquals(150.76, summary.netCostUsd(), EPS);
    assertEquals(0.0, summary.lossKwh(), EPS);
    assertEquals(0.0, summary.systemResidualKwh(), EPS);
    assertEquals(0.0, summary.unmetKwh(), EPS);
  }

  @Test void manualScenarioReproducesValidatedEnergyTotals() {
    var result = new CompleteEnergyScenario().run(CompleteEnergyScenario.Strategy.MANUAL);
    var summary = result.summary();
    assertEquals(24, result.hours().size());
    assertEquals(812.85, summary.importKwh(), EPS);
    assertEquals(130.15, summary.dischargeKwh(), EPS);
    assertEquals(60.0, summary.chargeKwh(), EPS);
    assertEquals(9.85, summary.lossKwh(), EPS);
    assertEquals(20.0, summary.finalStoredKwh(), EPS);
    assertEquals(116.215, summary.netCostUsd(), EPS);
    assertEquals(0.0, summary.systemResidualKwh(), EPS);
    assertEquals(0.0, summary.unmetKwh(), EPS);
    assertEquals(0.0, summary.curtailedKwh(), EPS);
  }

  @Test void repeatedRunsAreIndependentAndDeterministic() {
    var scenario = new CompleteEnergyScenario();
    var first = scenario.run(CompleteEnergyScenario.Strategy.MANUAL);
    scenario.run(CompleteEnergyScenario.Strategy.IDLE);
    assertEquals(first, scenario.run(CompleteEnergyScenario.Strategy.MANUAL));
    assertThrows(UnsupportedOperationException.class, () -> first.hours().clear());
  }
}
