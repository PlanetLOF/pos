package org.knnk.pos.loyalty.service;
import java.util.List; import java.util.UUID;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import org.knnk.pos.common.web.NotFoundException;
import org.knnk.pos.loyalty.domain.*; import org.knnk.pos.loyalty.dto.LoyaltyDtos.*; import org.knnk.pos.loyalty.repo.*;
@Service @Transactional
public class LoyaltyService {
    private final CustomerRepository customerRepo; private final LoyaltyAccountRepository accountRepo; private final PointsTransactionRepository txRepo;
    public LoyaltyService(CustomerRepository customerRepo, LoyaltyAccountRepository accountRepo, PointsTransactionRepository txRepo) { this.customerRepo = customerRepo; this.accountRepo = accountRepo; this.txRepo = txRepo; }
    public CustomerResponse createCustomer(CreateCustomerRequest req) {
        Customer c = new Customer(); c.setFirstName(req.firstName()); c.setLastName(req.lastName()); c.setEmail(req.email()); c.setPhone(req.phone());
        c = customerRepo.save(c);
        LoyaltyAccount a = new LoyaltyAccount(); a.setCustomerId(c.getId()); a.setPoints(0); a.setTier("BRONZE"); accountRepo.save(a);
        return toC(c);
    }
    @Transactional(readOnly=true) public org.knnk.pos.common.web.PageResponse<CustomerResponse> listCustomers(org.springframework.data.domain.Pageable pageable) { return org.knnk.pos.common.web.PageResponse.of(customerRepo.findAll(pageable), this::toC); }
    @Transactional(readOnly=true) public LoyaltyAccountResponse getAccount(UUID customerId) {
        LoyaltyAccount a = accountRepo.findByCustomerId(customerId).orElseThrow(() -> new NotFoundException("Loyalty account not found for customer: " + customerId));
        return new LoyaltyAccountResponse(a.getId(), a.getCustomerId(), a.getPoints(), a.getTier());
    }
    public PointsTransactionResponse applyPoints(PointsRequest req) {
        LoyaltyAccount a = accountRepo.findByCustomerId(req.customerId()).orElseThrow(() -> new NotFoundException("Loyalty account not found for customer: " + req.customerId()));
        a.setPoints(a.getPoints() + req.points());
        a.setTier(LoyaltyTiers.tierFor(a.getPoints()));
        accountRepo.save(a);
        PointsTransaction tx = new PointsTransaction(); tx.setLoyaltyAccountId(a.getId()); tx.setPoints(req.points()); tx.setType(req.type()); tx.setReferenceId(req.referenceId());
        tx = txRepo.save(tx);
        return new PointsTransactionResponse(tx.getId(), tx.getLoyaltyAccountId(), tx.getPoints(), tx.getType(), tx.getReferenceId());
    }
    @Transactional(readOnly=true) public List<PointsTransactionResponse> history(UUID customerId) {
        LoyaltyAccount a = accountRepo.findByCustomerId(customerId).orElseThrow(() -> new NotFoundException("Loyalty account not found for customer: " + customerId));
        return txRepo.findByLoyaltyAccountId(a.getId()).stream().map(t -> new PointsTransactionResponse(t.getId(), t.getLoyaltyAccountId(), t.getPoints(), t.getType(), t.getReferenceId())).toList();
    }
    private CustomerResponse toC(Customer c) { return new CustomerResponse(c.getId(), c.getFirstName(), c.getLastName(), c.getEmail(), c.getPhone()); }
}
