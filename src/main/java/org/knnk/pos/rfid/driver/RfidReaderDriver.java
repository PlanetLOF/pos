package org.knnk.pos.rfid.driver;

import java.util.List;

/**
 * Port for RFID hardware. A production driver speaks LLRP or the vendor SDK;
 * the simulated driver feeds EPCs from memory for development and tests.
 */
public interface RfidReaderDriver {

    String name();

    boolean supports(String serialNumber);

    List<String> readEpcs(String serialNumber);
}
