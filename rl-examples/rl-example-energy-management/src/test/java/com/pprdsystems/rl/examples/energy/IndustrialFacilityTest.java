package com.pprdsystems.rl.examples.energy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IndustrialFacilityTest {
    private final IndustrialFacility facility = new IndustrialFacility(20, 100);

    @Test
    void calculatesIdlePartialAndFullDemand() {
        assertEquals(20, facility.demandAt(0, 0).energyKwh(), 1e-9);
        assertEquals(95, facility.demandAt(8, 0.75).energyKwh(), 1e-9);
        assertEquals(120, facility.demandAt(9, 1).energyKwh(), 1e-9);
    }

    @Test
    void calculatesDailyDemand() {
        assertEquals(1430, facility.dailyDemandKwh(ProductionSchedule.exampleDay()), 1e-9);
    }

    @Test
    void rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> new IndustrialFacility(-1, 100));
        assertThrows(IllegalArgumentException.class, () -> new IndustrialFacility(20, Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> facility.demandAt(24, 1));
        assertThrows(IllegalArgumentException.class, () -> facility.demandAt(0, 1.1));
        assertThrows(IllegalArgumentException.class, () -> facility.demandAt(0, Double.NaN));
    }

    @Test
    void scheduleIsImmutableAndValidated() {
        double[] values = new double[24];
        ProductionSchedule schedule = new ProductionSchedule(values);
        values[0] = 1;
        assertEquals(0, schedule.utilizationAt(0), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> new ProductionSchedule(new double[23]));
        values[1] = -1;
        assertThrows(IllegalArgumentException.class, () -> new ProductionSchedule(values));
        assertThrows(IllegalArgumentException.class, () -> schedule.utilizationAt(-1));
    }
}
