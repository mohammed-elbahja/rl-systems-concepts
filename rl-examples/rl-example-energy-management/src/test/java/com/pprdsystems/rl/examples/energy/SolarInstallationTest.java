package com.pprdsystems.rl.examples.energy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SolarInstallationTest {
    private final SolarInstallation solar = new SolarInstallation(80.0);

    @Test
    void calculatesNightPartialAndFullGeneration() {
        assertEquals(0, solar.generationAt(0, 0).energyKwh(), 1e-9);
        assertEquals(45, solar.generationAt(9, 0.5625).averagePowerKw(), 1e-9);
        assertEquals(80, solar.generationAt(12, 1).energyKwh(), 1e-9);
    }

    @Test
    void calculatesDailyGeneration() {
        assertEquals(547, solar.dailyGenerationKwh(SolarGenerationProfile.exampleSunnyDay()), 1e-9);
    }

    @Test
    void rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> new SolarInstallation(-1));
        assertThrows(IllegalArgumentException.class, () -> new SolarInstallation(Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> solar.generationAt(24, 1));
        assertThrows(IllegalArgumentException.class, () -> solar.generationAt(0, -0.1));
        assertThrows(IllegalArgumentException.class, () -> solar.generationAt(0, 1.1));
        assertThrows(IllegalArgumentException.class, () -> solar.generationAt(0, Double.NaN));
    }

    @Test
    void profileIsImmutableAndValidated() {
        double[] factors = new double[24];
        SolarGenerationProfile profile = new SolarGenerationProfile(factors);
        factors[0] = 1;
        assertEquals(0, profile.generationFactorAt(0), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> new SolarGenerationProfile(new double[23]));
        factors[1] = Double.NaN;
        assertThrows(IllegalArgumentException.class, () -> new SolarGenerationProfile(factors));
        assertThrows(IllegalArgumentException.class, () -> profile.generationFactorAt(-1));
    }

    @Test
    void comparesSolarGenerationWithFacilityDemand() {
        IndustrialFacility facility = new IndustrialFacility(20, 100);
        ProductionSchedule schedule = ProductionSchedule.exampleDay();
        SolarGenerationProfile profile = SolarGenerationProfile.exampleSunnyDay();
        double deficit = 0;
        double surplus = 0;
        for (int hour = 0; hour < 24; hour++) {
            double net = facility.demandAt(hour, schedule.utilizationAt(hour)).energyKwh()
                    - solar.generationAt(hour, profile.generationFactorAt(hour)).energyKwh();
            deficit += Math.max(0, net);
            surplus += Math.max(0, -net);
        }
        assertEquals(893, deficit, 1e-9);
        assertEquals(10, surplus, 1e-9);
    }
}
