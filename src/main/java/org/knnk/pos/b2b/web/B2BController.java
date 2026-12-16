package org.knnk.pos.b2b.web;
import jakarta.validation.Valid; import java.util.List; import java.util.UUID;
import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
import org.knnk.pos.b2b.dto.B2BDtos.*; import org.knnk.pos.b2b.service.B2BService;
@RestController @RequestMapping("/api/v1/b2b")
public class B2BController {
    private final B2BService service; public B2BController(B2BService service) { this.service = service; }
    @PostMapping("/accounts") @ResponseStatus(HttpStatus.CREATED) public AccountResponse createAccount(@Valid @RequestBody CreateAccountRequest req) { return service.createAccount(req); }
    @GetMapping("/accounts") public List<AccountResponse> listAccounts() { return service.listAccounts(); }
    @PostMapping("/quotes") @ResponseStatus(HttpStatus.CREATED) public QuoteResponse createQuote(@Valid @RequestBody CreateQuoteRequest req) { return service.createQuote(req); }
    @GetMapping("/stores/{storeId}/quotes") public List<QuoteResponse> listQuotes(@PathVariable UUID storeId) { return service.listQuotes(storeId); }
    @PostMapping("/invoices") @ResponseStatus(HttpStatus.CREATED) public InvoiceResponse createInvoice(@Valid @RequestBody CreateInvoiceRequest req) { return service.createInvoice(req); }
    @GetMapping("/stores/{storeId}/invoices") public List<InvoiceResponse> listInvoices(@PathVariable UUID storeId) { return service.listInvoices(storeId); }
}
