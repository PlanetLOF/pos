package org.knnk.pos.accounting.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.UUID;
import org.knnk.pos.accounting.domain.JournalEntry;
import org.knnk.pos.accounting.domain.JournalLine;
import org.knnk.pos.accounting.domain.LedgerAccount;
import org.knnk.pos.accounting.repo.JournalEntryRepository;
import org.knnk.pos.accounting.repo.JournalLineRepository;
import org.knnk.pos.accounting.repo.LedgerAccountRepository;
import org.knnk.pos.common.events.OutboxEvent;
import org.knnk.pos.sales.events.SaleEvents.Line;
import org.knnk.pos.sales.events.SaleEvents.SaleCompletedEvent;
import org.knnk.pos.sales.events.SaleEvents.SaleReturnedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * Posts sales and returns to the ledger. Idempotent: each journal entry is
 * keyed by (reference type, reference id), so outbox redelivery is harmless.
 */
@Component
public class AccountingEventListener {

    static final String SALE_REF = "SALE";
    static final String SALE_RETURN_REF = "SALE_RETURN";

    private final ObjectMapper objectMapper;
    private final LedgerAccountRepository ledgerRepo;
    private final JournalEntryRepository entryRepo;
    private final JournalLineRepository lineRepo;

    public AccountingEventListener(ObjectMapper objectMapper, LedgerAccountRepository ledgerRepo,
            JournalEntryRepository entryRepo, JournalLineRepository lineRepo) {
        this.objectMapper = objectMapper;
        this.ledgerRepo = ledgerRepo;
        this.entryRepo = entryRepo;
        this.lineRepo = lineRepo;
    }

    @EventListener
    public void onDomainEvent(OutboxEvent event) {
        try {
            switch (event.eventType()) {
                case "SaleCompleted" -> handleSaleCompleted(objectMapper.readValue(event.payload(), SaleCompletedEvent.class));
                case "SaleReturned" -> handleSaleReturned(objectMapper.readValue(event.payload(), SaleReturnedEvent.class));
                default -> { }
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Accounting failed to process event " + event.eventType(), ex);
        }
    }

    private void handleSaleCompleted(SaleCompletedEvent event) {
        if (entryRepo.existsByReferenceTypeAndReferenceId(SALE_REF, event.saleId())) {
            return;
        }
        BigDecimal tax = event.lines().stream().map(Line::taxAmount)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        UUID entryId = createEntry(event.storeId(), "Sale " + event.saleId(), SALE_REF, event.saleId());
        postLine(entryId, "1000", event.total(), BigDecimal.ZERO);
        postLine(entryId, "4000", BigDecimal.ZERO, event.total().subtract(tax));
        if (tax.signum() > 0) {
            postLine(entryId, "2200", BigDecimal.ZERO, tax);
        }
        BigDecimal cogs = event.lines().stream()
                .map(l -> l.unitCost() == null ? BigDecimal.ZERO : l.unitCost().multiply(BigDecimal.valueOf(l.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (cogs.signum() > 0) {
            postLine(entryId, "5000", cogs, BigDecimal.ZERO);
            postLine(entryId, "1400", BigDecimal.ZERO, cogs);
        }
    }

    private void handleSaleReturned(SaleReturnedEvent event) {
        if (entryRepo.existsByReferenceTypeAndReferenceId(SALE_RETURN_REF, event.saleId())) {
            return;
        }
        BigDecimal tax = event.taxAmount() == null ? BigDecimal.ZERO : event.taxAmount();
        UUID entryId = createEntry(event.storeId(), "Return " + event.saleId(), SALE_RETURN_REF, event.saleId());
        postLine(entryId, "4100", event.amount().subtract(tax), BigDecimal.ZERO);
        if (tax.signum() > 0) {
            postLine(entryId, "2200", tax, BigDecimal.ZERO);
        }
        postLine(entryId, "1000", BigDecimal.ZERO, event.amount());
        if (event.costAmount() != null && event.costAmount().signum() > 0) {
            postLine(entryId, "1400", event.costAmount(), BigDecimal.ZERO);
            postLine(entryId, "5000", BigDecimal.ZERO, event.costAmount());
        }
    }

    private UUID createEntry(UUID storeId, String description, String referenceType, UUID referenceId) {
        JournalEntry entry = new JournalEntry();
        entry.setStoreId(storeId);
        entry.setDate(LocalDate.now(ZoneOffset.UTC));
        entry.setDescription(description);
        entry.setReferenceType(referenceType);
        entry.setReferenceId(referenceId);
        return entryRepo.save(entry).getId();
    }

    private void postLine(UUID entryId, String accountCode, BigDecimal debit, BigDecimal credit) {
        LedgerAccount account = ledgerRepo.findByCode(accountCode)
                .orElseThrow(() -> new IllegalStateException("Missing ledger account " + accountCode));
        JournalLine line = new JournalLine();
        line.setJournalEntryId(entryId);
        line.setLedgerAccountId(account.getId());
        line.setDebit(debit);
        line.setCredit(credit);
        lineRepo.save(line);
    }
}
