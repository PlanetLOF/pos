package org.knnk.pos.rfid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.knnk.pos.catalog.domain.RfidTag;
import org.knnk.pos.catalog.repo.RfidTagRepository;
import org.knnk.pos.common.context.StoreAccessGuard;
import org.knnk.pos.common.web.BusinessRuleException;
import org.knnk.pos.rfid.domain.RfidScanSession;
import org.knnk.pos.rfid.dto.RfidDtos.RecordReadsRequest;
import org.knnk.pos.rfid.repo.RfidReaderRepository;
import org.knnk.pos.rfid.repo.RfidScanReadRepository;
import org.knnk.pos.rfid.repo.RfidScanSessionRepository;
import org.knnk.pos.rfid.service.RfidService;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RfidServiceTest {

    @Mock RfidReaderRepository readerRepo;
    @Mock RfidScanSessionRepository sessionRepo;
    @Mock RfidScanReadRepository readRepo;
    @Mock RfidTagRepository tagRepo;
    @Mock StoreAccessGuard guard;

    @InjectMocks RfidService service;

    private RfidScanSession session(String status) {
        RfidScanSession session = new RfidScanSession();
        session.setId(UUID.randomUUID());
        session.setStoreId(UUID.randomUUID());
        session.setStatus(status);
        session.setTagsCount(0);
        return session;
    }

    @Test
    void recordsReadsAndResolvesKnownTags() {
        RfidScanSession session = session("OPEN");
        when(sessionRepo.findById(session.getId())).thenReturn(Optional.of(session));
        RfidTag tag = new RfidTag();
        tag.setEpc("EPC-1");
        tag.setVariantId(UUID.randomUUID());
        when(tagRepo.findByEpc("EPC-1")).thenReturn(Optional.of(tag));
        when(tagRepo.findByEpc("EPC-2")).thenReturn(Optional.empty());
        when(sessionRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = service.readTags(session.getId(), new RecordReadsRequest(List.of("EPC-1", "EPC-2", " ")));

        assertEquals(2, response.recorded());
        assertEquals(2, response.tagsCount());
        verify(readRepo, times(2)).save(any());
    }

    @Test
    void rejectsClosedSession() {
        RfidScanSession session = session("CLOSED");
        when(sessionRepo.findById(session.getId())).thenReturn(Optional.of(session));

        assertThrows(BusinessRuleException.class, () -> service.readTags(session.getId(), new RecordReadsRequest(List.of("EPC-1"))));
    }
}
