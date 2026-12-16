package org.knnk.pos.b2b.service;
import java.util.List; import java.util.UUID;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import org.knnk.pos.b2b.domain.*;
import org.knnk.pos.common.context.StoreAccessGuard; import org.knnk.pos.b2b.dto.B2BDtos.*; import org.knnk.pos.b2b.repo.*; import org.knnk.pos.common.web.NotFoundException;
@Service @Transactional
public class B2BService {
    private final BusinessAccountRepository accountRepo; private final QuoteRepository quoteRepo; private final InvoiceRepository invoiceRepo;
    private final StoreAccessGuard storeGuard;
    public B2BService(BusinessAccountRepository accountRepo, QuoteRepository quoteRepo, InvoiceRepository invoiceRepo, StoreAccessGuard storeGuard) { this.accountRepo = accountRepo; this.quoteRepo = quoteRepo; this.invoiceRepo = invoiceRepo; this.storeGuard = storeGuard; }
    public AccountResponse createAccount(CreateAccountRequest req) {
        BusinessAccount a = new BusinessAccount(); a.setCompanyName(req.companyName()); a.setTaxId(req.taxId()); a.setCreditLimit(req.creditLimit()); a.setPaymentTermsDays(req.paymentTermsDays());
        a = accountRepo.save(a); return new AccountResponse(a.getId(), a.getCompanyName(), a.getTaxId(), a.getCreditLimit(), a.getPaymentTermsDays(), a.isActive());
    }
    @Transactional(readOnly=true) public List<AccountResponse> listAccounts() { return accountRepo.findAll().stream().map(a -> new AccountResponse(a.getId(), a.getCompanyName(), a.getTaxId(), a.getCreditLimit(), a.getPaymentTermsDays(), a.isActive())).toList(); }
    public QuoteResponse createQuote(CreateQuoteRequest req) {
        storeGuard.check(req.storeId());
        accountRepo.findById(req.accountId()).orElseThrow(() -> new NotFoundException("Account not found: " + req.accountId()));
        Quote q = new Quote(); q.setStoreId(req.storeId()); q.setAccountId(req.accountId()); q.setTotalAmount(req.totalAmount()); q.setCurrency(req.currency()); q.setStatus("DRAFT");
        q = quoteRepo.save(q); return toQ(q);
    }
    @Transactional(readOnly=true) public List<QuoteResponse> listQuotes(UUID storeId) { storeGuard.check(storeId); return quoteRepo.findByStoreId(storeId).stream().map(this::toQ).toList(); }
    public InvoiceResponse createInvoice(CreateInvoiceRequest req) {
        storeGuard.check(req.storeId());
        accountRepo.findById(req.accountId()).orElseThrow(() -> new NotFoundException("Account not found: " + req.accountId()));
        Invoice i = new Invoice(); i.setStoreId(req.storeId()); i.setAccountId(req.accountId()); i.setQuoteId(req.quoteId()); i.setTotalAmount(req.totalAmount()); i.setCurrency(req.currency()); i.setDueDate(req.dueDate()); i.setStatus("DRAFT");
        i = invoiceRepo.save(i); return toI(i);
    }
    @Transactional(readOnly=true) public List<InvoiceResponse> listInvoices(UUID storeId) { storeGuard.check(storeId); return invoiceRepo.findByStoreId(storeId).stream().map(this::toI).toList(); }
    private QuoteResponse toQ(Quote q) { return new QuoteResponse(q.getId(), q.getStoreId(), q.getAccountId(), q.getStatus(), q.getTotalAmount(), q.getCurrency()); }
    private InvoiceResponse toI(Invoice i) { return new InvoiceResponse(i.getId(), i.getStoreId(), i.getAccountId(), i.getQuoteId(), i.getStatus(), i.getTotalAmount(), i.getCurrency(), i.getDueDate()); }
}
