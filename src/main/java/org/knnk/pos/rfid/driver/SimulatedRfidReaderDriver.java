package org.knnk.pos.rfid.driver;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.springframework.stereotype.Component;

@Component
public class SimulatedRfidReaderDriver implements RfidReaderDriver {

    private final Map<String, Queue<String>> pending = new ConcurrentHashMap<>();

    @Override
    public String name() {
        return "simulated";
    }

    @Override
    public boolean supports(String serialNumber) {
        return serialNumber != null && serialNumber.startsWith("SIM");
    }

    /** Queues an EPC as if the antenna had just read it. */
    public void enqueue(String serialNumber, String epc) {
        pending.computeIfAbsent(serialNumber, key -> new ConcurrentLinkedQueue<>()).add(epc);
    }

    @Override
    public List<String> readEpcs(String serialNumber) {
        Queue<String> queue = pending.get(serialNumber);
        if (queue == null) {
            return List.of();
        }
        List<String> epcs = new ArrayList<>();
        String epc;
        while ((epc = queue.poll()) != null) {
            epcs.add(epc);
        }
        return epcs;
    }
}
