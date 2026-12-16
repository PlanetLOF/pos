package org.knnk.pos.accounting.service;
import java.math.BigDecimal; import java.util.List; import java.util.UUID;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import org.knnk.pos.accounting.domain.*; import org.knnk.pos.accounting.dto.AccountingDtos.*; import org.knnk.pos.accounting.repo.*;
import org.knnk.pos.tax.repo.TaxRateRepository;
import org.knnk.pos.tax.domain.TaxRate; import org.knnk.pos.common.context.StoreAccessGuard;
import org.knnk.pos.common.web.NotFoundException;
@Service @Transactional
public class AccountingService {
    private final LedgerAccountRepository ledgerRepo; private final JournalEntryRepository entryRepo; private final JournalLineRepository lineRepo; private final TaxRateRepository taxRepo;
    private final StoreAccessGuard storeGuard;
    public AccountingService(LedgerAccountRepository ledgerRepo, JournalEntryRepository entryRepo, JournalLineRepository lineRepo, TaxRateRepository taxRepo, StoreAccessGuard storeGuard) { this.ledgerRepo = ledgerRepo; this.entryRepo = entryRepo; this.lineRepo = lineRepo; this.taxRepo = taxRepo; this.storeGuard = storeGuard; }
    public LedgerAccountResponse createLedgerAccount(CreateLedgerAccountRequest req) {
        LedgerAccount a = new LedgerAccount(); a.setCode(req.code()); a.setName(req.name()); a.setType(req.type()); a = ledgerRepo.save(a);
        return new LedgerAccountResponse(a.getId(), a.getCode(), a.getName(), a.getType());
    }
    @Transactional(readOnly=true) public List<LedgerAccountResponse> listLedgerAccounts() { return ledgerRepo.findAll().stream().map(a -> new LedgerAccountResponse(a.getId(), a.getCode(), a.getName(), a.getType())).toList(); }
    public JournalEntryResponse createJournalEntry(CreateJournalEntryRequest req) {
        storeGuard.check(req.storeId());
        BigDecimal debit = req.lines().stream().map(JournalLineRequest::debit).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal credit = req.lines().stream().map(JournalLineRequest::credit).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (debit.compareTo(credit) != 0) throw new IllegalArgumentException("Journal entry must balance (debits must equal credits)");
        JournalEntry e = new JournalEntry(); e.setStoreId(req.storeId()); e.setDate(req.date()); e.setDescription(req.description()); e.setReferenceType(req.referenceType()); e.setReferenceId(req.referenceId());
        e = entryRepo.save(e);
        for (JournalLineRequest l : req.lines()) {
            ledgerRepo.findById(l.ledgerAccountId()).orElseThrow(() -> new NotFoundException("Ledger account not found: " + l.ledgerAccountId()));
            JournalLine line = new JournalLine(); line.setJournalEntryId(e.getId()); line.setLedgerAccountId(l.ledgerAccountId()); line.setDebit(l.debit()); line.setCredit(l.credit());
            lineRepo.save(line);
        }
        return getJournalEntry(e.getId());
    }
    @Transactional(readOnly=true) public JournalEntryResponse getJournalEntry(UUID id) {
        JournalEntry e = entryRepo.findById(id).orElseThrow(() -> new NotFoundException("Journal entry not found: " + id));
        storeGuard.check(e.getStoreId());
        List<JournalLineResponse> lines = lineRepo.findByJournalEntryId(id).stream().map(l -> new JournalLineResponse(l.getId(), l.getLedgerAccountId(), l.getDebit(), l.getCredit())).toList();
        return new JournalEntryResponse(e.getId(), e.getStoreId(), e.getDate(), e.getDescription(), e.getReferenceType(), e.getReferenceId(), lines);
    }
    @Transactional(readOnly=true) public org.knnk.pos.common.web.PageResponse<JournalEntryResponse> listJournalEntries(UUID storeId, org.springframework.data.domain.Pageable pageable) {
        storeGuard.check(storeId);
        return org.knnk.pos.common.web.PageResponse.of(entryRepo.findByStoreId(storeId, pageable), e -> getJournalEntry(e.getId()));
    }
    public TaxRateResponse createTaxRate(CreateTaxRateRequest req) {
        TaxRate t = new TaxRate(); t.setName(req.name()); t.setRate(req.rate()); t = taxRepo.save(t);
        return new TaxRateResponse(t.getId(), t.getName(), t.getRate(), t.isActive());
    }
    @Transactional(readOnly=true) public List<TaxRateResponse> listTaxRates() { return taxRepo.findAll().stream().map(t -> new TaxRateResponse(t.getId(), t.getName(), t.getRate(), t.isActive())).toList(); }
}
