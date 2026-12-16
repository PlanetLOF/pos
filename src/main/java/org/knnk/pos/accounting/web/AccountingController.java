package org.knnk.pos.accounting.web;
import jakarta.validation.Valid; import java.util.List; import java.util.UUID;
import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
import org.knnk.pos.accounting.dto.AccountingDtos.*; import org.knnk.pos.accounting.service.AccountingService;
@RestController @RequestMapping("/api/v1/accounting")
public class AccountingController {
    private final AccountingService service; public AccountingController(AccountingService service) { this.service = service; }
    @PostMapping("/ledger-accounts") @ResponseStatus(HttpStatus.CREATED) public LedgerAccountResponse createLedger(@Valid @RequestBody CreateLedgerAccountRequest req) { return service.createLedgerAccount(req); }
    @GetMapping("/ledger-accounts") public List<LedgerAccountResponse> listLedger() { return service.listLedgerAccounts(); }
    @PostMapping("/journal-entries") @ResponseStatus(HttpStatus.CREATED) public JournalEntryResponse createJournal(@Valid @RequestBody CreateJournalEntryRequest req) { return service.createJournalEntry(req); }
    @GetMapping("/journal-entries/{id}") public JournalEntryResponse getJournal(@PathVariable UUID id) { return service.getJournalEntry(id); }
    @GetMapping("/stores/{storeId}/journal-entries") public org.knnk.pos.common.web.PageResponse<JournalEntryResponse> listJournals(@PathVariable UUID storeId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) { return service.listJournalEntries(storeId, org.knnk.pos.common.web.PageRequests.newestFirst(page, size)); }
    @PostMapping("/tax-rates") @ResponseStatus(HttpStatus.CREATED) public TaxRateResponse createTax(@Valid @RequestBody CreateTaxRateRequest req) { return service.createTaxRate(req); }
    @GetMapping("/tax-rates") public List<TaxRateResponse> listTaxes() { return service.listTaxRates(); }
}
