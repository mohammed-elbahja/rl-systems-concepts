package com.pprdsystems.rl.examples.energy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BatteryStorageTest {
  private static final double EPS = 1e-9;

  private BatteryStorage battery(double initial) {
    return new BatteryStorage(new BatteryConfiguration(
        200, initial, 50, 50, 0.95, 0.95, 0.10, 0.90));
  }

  @Test
  void chargesWithLoss() {
    BatteryStorage battery = battery(100);
    BatteryOperationResult result = battery.charge(10, 1);
    assertEquals(10, result.inputEnergyKwh(), EPS);
    assertEquals(9.5, result.outputEnergyKwh(), EPS);
    assertEquals(0.5, result.energyLossKwh(), EPS);
    assertEquals(109.5, battery.state().storedEnergyKwh(), EPS);
    assertEquals(0.5475, battery.state().stateOfCharge(), EPS);
  }

  @Test
  void dischargesWithLoss() {
    BatteryStorage battery = battery(100);
    BatteryOperationResult result = battery.discharge(40, 1);
    assertEquals(40, result.outputEnergyKwh(), EPS);
    assertEquals(40 / 0.95, result.inputEnergyKwh(), EPS);
    assertEquals(result.inputEnergyKwh() - 40, result.energyLossKwh(), EPS);
    assertEquals(100 - 40 / 0.95, battery.state().storedEnergyKwh(), EPS);
  }

  @Test
  void respectsPowerAndDuration() {
    BatteryStorage battery = battery(100);
    assertEquals(12.5, battery.charge(100, 0.25).inputEnergyKwh(), EPS);
    assertEquals(12.5, battery.discharge(100, 0.25).outputEnergyKwh(), EPS);
  }

  @Test
  void respectsUpperAndLowerLimits() {
    BatteryStorage full = battery(175);
    assertEquals(5 / 0.95, full.charge(50, 1).inputEnergyKwh(), EPS);
    assertEquals(180, full.state().storedEnergyKwh(), EPS);
    assertEquals(0, full.charge(50, 1).inputEnergyKwh(), EPS);
    BatteryStorage empty = battery(25);
    assertEquals(4.75, empty.discharge(50, 1).outputEnergyKwh(), EPS);
    assertEquals(20, empty.state().storedEnergyKwh(), EPS);
    assertEquals(0, empty.discharge(50, 1).outputEnergyKwh(), EPS);
  }

  @Test
  void rejectsInvalidOperationsWithoutMutation() {
    BatteryStorage battery = battery(100);
    assertThrows(IllegalArgumentException.class, () -> battery.charge(-1, 1));
    assertThrows(IllegalArgumentException.class, () -> battery.discharge(1, 0));
    assertThrows(IllegalArgumentException.class, () -> battery.charge(Double.NaN, 1));
    assertThrows(IllegalArgumentException.class, () -> battery.discharge(1, Double.POSITIVE_INFINITY));
    assertEquals(100, battery.state().storedEnergyKwh(), EPS);
    assertEquals(0, battery.charge(0, 1).inputEnergyKwh(), EPS);
  }

  @Test
  void rejectsInvalidConfiguration() {
    assertThrows(IllegalArgumentException.class, () -> battery(10));
    assertThrows(IllegalArgumentException.class, () -> battery(190));
    assertThrows(IllegalArgumentException.class, () -> new BatteryConfiguration(
        200, 100, 50, 50, 0, 0.95, 0.1, 0.9));
  }
}
