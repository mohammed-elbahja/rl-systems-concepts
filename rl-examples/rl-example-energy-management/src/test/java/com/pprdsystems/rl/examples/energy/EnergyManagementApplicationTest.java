package com.pprdsystems.rl.examples.energy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class EnergyManagementApplicationTest {
    @Test
    void reportsInitializationStatus() {
        assertEquals("Energy management system initialized",
                EnergyManagementApplication.status());
    }
}
