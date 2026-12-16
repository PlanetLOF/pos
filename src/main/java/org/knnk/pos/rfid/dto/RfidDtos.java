package org.knnk.pos.rfid.dto;
import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.NotNull;
import java.time.Instant; import java.util.UUID;
public class RfidDtos {
    public record RegisterReaderRequest(@NotNull UUID storeId, @NotBlank String name, @NotBlank String serialNumber, String location) {}
    public record ReaderResponse(UUID id, UUID storeId, String name, String serialNumber, String location, boolean active) {}
    public record StartScanSessionRequest(@NotNull UUID storeId, @NotNull UUID readerId, @NotBlank String type) {}
    public record ScanSessionResponse(UUID id, UUID storeId, UUID readerId, String type, String status, Instant startedAt, Instant endedAt, int tagsCount) {}
    public record CloseScanSessionRequest(int tagsCount) {}
    public record RecordReadsRequest(java.util.List<String> epcs) {}
    public record RecordReadsResponse(UUID sessionId, int recorded, int tagsCount) {}
    public record ScanReadResponse(UUID id, String epc, UUID variantId, java.time.Instant readAt) {}
}
