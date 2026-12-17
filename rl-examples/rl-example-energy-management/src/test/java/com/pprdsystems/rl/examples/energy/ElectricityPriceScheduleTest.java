package com.pprdsystems.rl.examples.energy;

import java.util.ArrayList;
import java.util.Collections;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ElectricityPriceScheduleTest {
  @Test void verifiesEveryHour() {
    ElectricityPriceSchedule schedule = ElectricityPriceSchedule.exampleDay();
    double[] expected = {0.08,0.08,0.08,0.08,0.08,0.08,0.18,0.18,0.18,0.18,
        0.12,0.12,0.12,0.12,0.12,0.12,0.30,0.30,0.30,0.30,0.30,0.10,0.10,0.10};
    for (int hour = 0; hour < 24; hour++) {
      assertEquals(expected[hour], schedule.tariffAt(hour).purchasePricePerKwh(), 1e-9);
      assertEquals(0.05, schedule.tariffAt(hour).exportPricePerKwh(), 1e-9);
    }
  }

  @Test void validatesAndCopiesSchedule() {
    var tariffs = new ArrayList<>(Collections.nCopies(24, new ElectricityTariff(0.1, 0.05)));
    ElectricityPriceSchedule schedule = new ElectricityPriceSchedule(tariffs);
    tariffs.clear();
    assertEquals(0.1, schedule.tariffAt(0).purchasePricePerKwh(), 1e-9);
    assertThrows(IllegalArgumentException.class, () -> new ElectricityPriceSchedule(tariffs));
    assertThrows(IllegalArgumentException.class, () -> schedule.tariffAt(-1));
    assertThrows(IllegalArgumentException.class, () -> schedule.tariffAt(24));
  }
}
