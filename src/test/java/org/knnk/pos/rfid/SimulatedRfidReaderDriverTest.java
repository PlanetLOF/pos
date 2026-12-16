package org.knnk.pos.rfid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.knnk.pos.rfid.driver.SimulatedRfidReaderDriver;

class SimulatedRfidReaderDriverTest {

    @Test
    void readsQueuedEpcsOnce() {
        SimulatedRfidReaderDriver driver = new SimulatedRfidReaderDriver();
        assertTrue(driver.supports("SIM-1"));
        assertFalse(driver.supports("LLRP-1"));

        driver.enqueue("SIM-1", "EPC-1");
        driver.enqueue("SIM-1", "EPC-2");

        assertEquals(List.of("EPC-1", "EPC-2"), driver.readEpcs("SIM-1"));
        assertEquals(List.of(), driver.readEpcs("SIM-1"));
    }
}
