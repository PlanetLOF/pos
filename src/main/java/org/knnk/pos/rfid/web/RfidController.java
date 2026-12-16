package org.knnk.pos.rfid.web;
import jakarta.validation.Valid; import java.util.List; import java.util.UUID;
import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
import org.knnk.pos.rfid.dto.RfidDtos.*; import org.knnk.pos.rfid.service.RfidService;
@RestController @RequestMapping("/api/v1/rfid")
public class RfidController {
    private final RfidService service; public RfidController(RfidService service) { this.service = service; }
    @PostMapping("/readers") @ResponseStatus(HttpStatus.CREATED) public ReaderResponse registerReader(@Valid @RequestBody RegisterReaderRequest req) { return service.registerReader(req); }
    @GetMapping("/stores/{storeId}/readers") public List<ReaderResponse> listReaders(@PathVariable UUID storeId) { return service.listReaders(storeId); }
    @PostMapping("/scan-sessions") @ResponseStatus(HttpStatus.CREATED) public ScanSessionResponse start(@Valid @RequestBody StartScanSessionRequest req) { return service.startSession(req); }
    @PostMapping("/scan-sessions/{id}/close") public ScanSessionResponse close(@PathVariable UUID id, @RequestBody CloseScanSessionRequest req) { return service.closeSession(id, req); }
    @GetMapping("/stores/{storeId}/scan-sessions") public List<ScanSessionResponse> listSessions(@PathVariable UUID storeId) { return service.listSessions(storeId); }
    @PostMapping("/scan-sessions/{id}/reads") @ResponseStatus(HttpStatus.CREATED) public RecordReadsResponse readTags(@PathVariable UUID id, @RequestBody RecordReadsRequest req) { return service.readTags(id, req); }
    @GetMapping("/scan-sessions/{id}/reads") public List<ScanReadResponse> listReads(@PathVariable UUID id) { return service.listReads(id); }
}
