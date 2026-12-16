package org.knnk.pos.accounting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.knnk.pos.accounting.domain.JournalEntry;
import org.knnk.pos.accounting.domain.JournalLine;
import org.knnk.pos.accounting.domain.LedgerAccount;
import org.knnk.pos.accounting.repo.JournalEntryRepository;
import org.knnk.pos.accounting.repo.JournalLineRepository;
import org.knnk.pos.accounting.repo.LedgerAccountRepository;
import org.knnk.pos.accounting.service.AccountingEventListener;
import org.knnk.pos.common.events.OutboxEvent;
import org.knnk.pos.sales.events.SaleEvents.Line;
import org.knnk.pos.sales.events.SaleEvents.SaleCompletedEvent;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class AccountingEventListenerTest {

    @Mock LedgerAccountRepository ledgerRepo;
    @Mock JournalEntryRepository entryRepo;
    @Mock JournalLineRepository lineRepo;

    ObjectMapper mapper = new ObjectMapper();
    AccountingEventListener listener;

    UUID storeId = UUID.randomUUID();
    UUID saleId = UUID.randomUUID();
    UUID entryId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        listener = new AccountingEventListener(mapper, ledgerRepo, entryRepo, lineRepo);
    }

    private OutboxEvent event() {
        SaleCompletedEvent payload = new SaleCompletedEvent(saleId, storeId, null, "USD", new BigDecimal("50.00"),
                List.of(new Line(UUID.randomUUID(), 2, new BigDecimal("25.00"), new BigDecimal("50.00"), new BigDecimal("10.00"), new BigDecimal("5.00"))));
        return new OutboxEvent("SaleCompleted", mapper.writeValueAsString(payload));
    }

    private LedgerAccount account(String code) {
        LedgerAccount account = new LedgerAccount();
        account.setId(accountId(code));
        account.setCode(code);
        account.setName(code);
        account.setType("ASSET");
        return account;
    }

    private UUID accountId(String code) {
        return UUID.nameUUIDFromBytes(code.getBytes());
    }

    @Test
    void postsBalancedEntryForSale() {
        when(entryRepo.existsByReferenceTypeAndReferenceId("SALE", saleId)).thenReturn(false);
        when(entryRepo.save(any())).thenAnswer(inv -> {
            JournalEntry entry = inv.getArgument(0);
            entry.setId(entryId);
            return entry;
        });
        when(ledgerRepo.findByCode("1000")).thenReturn(Optional.of(account("1000")));
        when(ledgerRepo.findByCode("4000")).thenReturn(Optional.of(account("4000")));
        when(ledgerRepo.findByCode("2200")).thenReturn(Optional.of(account("2200")));
        when(ledgerRepo.findByCode("5000")).thenReturn(Optional.of(account("5000")));
        when(ledgerRepo.findByCode("1400")).thenReturn(Optional.of(account("1400")));

        listener.onDomainEvent(event());

        ArgumentCaptor<JournalLine> captor = ArgumentCaptor.forClass(JournalLine.class);
        verify(lineRepo, org.mockito.Mockito.times(5)).save(captor.capture());
        List<JournalLine> lines = captor.getAllValues();
        BigDecimal debits = lines.stream().map(JournalLine::getDebit).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal credits = lines.stream().map(JournalLine::getCredit).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(new BigDecimal("60.00"), debits);
        assertEquals(new BigDecimal("60.00"), credits);
        java.util.Map<UUID, JournalLine> byAccount = lines.stream()
                .collect(java.util.stream.Collectors.toMap(JournalLine::getLedgerAccountId, l -> l, (a, b) -> a));
        assertEquals(new BigDecimal("50.00"), byAccount.get(accountId("1000")).getDebit());   // cash in
        assertEquals(new BigDecimal("40.00"), byAccount.get(accountId("4000")).getCredit());  // net revenue
        assertEquals(new BigDecimal("10.00"), byAccount.get(accountId("2200")).getCredit());  // tax payable
        assertEquals(new BigDecimal("10.00"), byAccount.get(accountId("5000")).getDebit());   // COGS
        assertEquals(new BigDecimal("10.00"), byAccount.get(accountId("1400")).getCredit());  // inventory out
    }

    @Test
    void skipsAlreadyPostedSale() {
        when(entryRepo.existsByReferenceTypeAndReferenceId("SALE", saleId)).thenReturn(true);

        listener.onDomainEvent(event());

        verify(entryRepo, never()).save(any());
        verify(lineRepo, never()).save(any());
    }
}
