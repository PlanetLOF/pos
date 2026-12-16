package org.knnk.pos.rfid.service;
import java.time.Instant; import java.util.List; import java.util.UUID;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import org.knnk.pos.common.context.StoreAccessGuard;
import org.knnk.pos.catalog.repo.RfidTagRepository;
import org.knnk.pos.common.web.BusinessRuleException;
import org.knnk.pos.common.web.NotFoundException; import org.knnk.pos.rfid.domain.*; import org.knnk.pos.rfid.dto.RfidDtos.*; import org.knnk.pos.rfid.repo.*;
@Service @Transactional
public class RfidService {
    private final RfidReaderRepository readerRepo; private final RfidScanSessionRepository sessionRepo;
    private final RfidScanReadRepository readRepo; private final RfidTagRepository tagRepo;
    private final StoreAccessGuard storeGuard;
    public RfidService(RfidReaderRepository readerRepo, RfidScanSessionRepository sessionRepo, RfidScanReadRepository readRepo, RfidTagRepository tagRepo, StoreAccessGuard storeGuard) { this.readerRepo = readerRepo; this.sessionRepo = sessionRepo; this.readRepo = readRepo; this.tagRepo = tagRepo; this.storeGuard = storeGuard; }
    public ReaderResponse registerReader(RegisterReaderRequest req) {
        RfidReader r = new RfidReader(); r.setStoreId(req.storeId()); r.setName(req.name()); r.setSerialNumber(req.serialNumber()); r.setLocation(req.location());
        r = readerRepo.save(r); return toR(r);
    }
    @Transactional(readOnly=true) public List<ReaderResponse> listReaders(UUID storeId) { storeGuard.check(storeId); return readerRepo.findByStoreId(storeId).stream().map(this::toR).toList(); }
    public ScanSessionResponse startSession(StartScanSessionRequest req) {
        storeGuard.check(req.storeId());
        readerRepo.findById(req.readerId()).orElseThrow(() -> new NotFoundException("Reader not found: " + req.readerId()));
        RfidScanSession s = new RfidScanSession(); s.setStoreId(req.storeId()); s.setReaderId(req.readerId()); s.setType(req.type()); s.setStatus("OPEN"); s.setStartedAt(Instant.now());
        s = sessionRepo.save(s); return toS(s);
    }
    public ScanSessionResponse closeSession(UUID sessionId, CloseScanSessionRequest req) {
        RfidScanSession s = sessionRepo.findById(sessionId).orElseThrow(() -> new NotFoundException("Scan session not found: " + sessionId));
        s.setStatus("CLOSED"); s.setEndedAt(Instant.now()); s.setTagsCount(req.tagsCount()); s = sessionRepo.save(s); return toS(s);
    }
    @Transactional(readOnly=true) public List<ScanSessionResponse> listSessions(UUID storeId) { storeGuard.check(storeId); return sessionRepo.findByStoreId(storeId).stream().map(this::toS).toList(); }
    public RecordReadsResponse readTags(UUID sessionId, RecordReadsRequest req) {
        RfidScanSession session = sessionRepo.findById(sessionId).orElseThrow(() -> new NotFoundException("Scan session not found: " + sessionId));
        storeGuard.check(session.getStoreId());
        if (!"OPEN".equals(session.getStatus())) {
            throw new BusinessRuleException("Scan session " + sessionId + " is not open");
        }
        int recorded = 0;
        if (req.epcs() != null) {
            for (String epc : req.epcs()) {
                if (epc == null || epc.isBlank()) continue;
                RfidScanRead read = new RfidScanRead();
                read.setSessionId(sessionId);
                read.setEpc(epc.trim());
                read.setReadAt(java.time.Instant.now());
                tagRepo.findByEpc(epc.trim()).ifPresent(tag -> read.setVariantId(tag.getVariantId()));
                readRepo.save(read);
                recorded++;
            }
        }
        session.setTagsCount(session.getTagsCount() + recorded);
        sessionRepo.save(session);
        return new RecordReadsResponse(sessionId, recorded, session.getTagsCount());
    }
    @Transactional(readOnly=true) public List<ScanReadResponse> listReads(UUID sessionId) {
        return readRepo.findBySessionId(sessionId).stream().map(r -> new ScanReadResponse(r.getId(), r.getEpc(), r.getVariantId(), r.getReadAt())).toList();
    }
    private ReaderResponse toR(RfidReader r) { return new ReaderResponse(r.getId(), r.getStoreId(), r.getName(), r.getSerialNumber(), r.getLocation(), r.isActive()); }
    private ScanSessionResponse toS(RfidScanSession s) { return new ScanSessionResponse(s.getId(), s.getStoreId(), s.getReaderId(), s.getType(), s.getStatus(), s.getStartedAt(), s.getEndedAt(), s.getTagsCount()); }
}
