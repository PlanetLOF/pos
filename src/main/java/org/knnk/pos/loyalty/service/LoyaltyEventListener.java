package org.knnk.pos.loyalty.service;

import java.math.BigDecimal;
import org.knnk.pos.common.events.OutboxEvent;
import org.knnk.pos.loyalty.domain.LoyaltyAccount;
import org.knnk.pos.loyalty.domain.LoyaltyTiers;
import org.knnk.pos.loyalty.domain.PointsTransaction;
import org.knnk.pos.loyalty.repo.LoyaltyAccountRepository;
import org.knnk.pos.loyalty.repo.PointsTransactionRepository;
import org.knnk.pos.sales.events.SaleEvents.SaleCompletedEvent;
import org.knnk.pos.sales.events.SaleEvents.SaleReturnedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * Earns one point per currency unit on completed sales and reverses a
 * proportional amount on returns. Idempotent per (account, sale, type).
 */
@Component
public class LoyaltyEventListener {

    private final ObjectMapper objectMapper;
    private final LoyaltyAccountRepository accountRepo;
    private final PointsTransactionRepository transactionRepo;

    public LoyaltyEventListener(ObjectMapper objectMapper, LoyaltyAccountRepository accountRepo,
            PointsTransactionRepository transactionRepo) {
        this.objectMapper = objectMapper;
        this.accountRepo = accountRepo;
        this.transactionRepo = transactionRepo;
    }

    @EventListener
    public void onDomainEvent(OutboxEvent event) {
        try {
            switch (event.eventType()) {
                case "SaleCompleted" -> earn(objectMapper.readValue(event.payload(), SaleCompletedEvent.class));
                case "SaleReturned" -> reverse(objectMapper.readValue(event.payload(), SaleReturnedEvent.class));
                default -> { }
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Loyalty failed to process event " + event.eventType(), ex);
        }
    }

    private void earn(SaleCompletedEvent event) {
        if (event.customerId() == null) {
            return;
        }
        LoyaltyAccount account = accountRepo.findByCustomerId(event.customerId()).orElse(null);
        if (account == null) {
            return;
        }
        long points = event.total().max(BigDecimal.ZERO).longValue();
        if (points <= 0 || transactionRepo.existsByLoyaltyAccountIdAndReferenceIdAndType(account.getId(), event.saleId(), "EARN")) {
            return;
        }
        account.setPoints(account.getPoints() + points);
        account.setTier(LoyaltyTiers.tierFor(account.getPoints()));
        accountRepo.save(account);
        record(account.getId(), points, "EARN", event.saleId());
    }

    private void reverse(SaleReturnedEvent event) {
        if (event.customerId() == null) {
            return;
        }
        LoyaltyAccount account = accountRepo.findByCustomerId(event.customerId()).orElse(null);
        if (account == null) {
            return;
        }
        long requested = event.amount().max(BigDecimal.ZERO).longValue();
        if (requested <= 0 || transactionRepo.existsByLoyaltyAccountIdAndReferenceIdAndType(account.getId(), event.saleId(), "ADJUST")) {
            return;
        }
        long deducted = Math.min(requested, account.getPoints());
        account.setPoints(account.getPoints() - deducted);
        account.setTier(LoyaltyTiers.tierFor(account.getPoints()));
        accountRepo.save(account);
        record(account.getId(), -deducted, "ADJUST", event.saleId());
    }

    private void record(java.util.UUID accountId, long points, String type, java.util.UUID referenceId) {
        PointsTransaction transaction = new PointsTransaction();
        transaction.setLoyaltyAccountId(accountId);
        transaction.setPoints(points);
        transaction.setType(type);
        transaction.setReferenceId(referenceId);
        transactionRepo.save(transaction);
    }
}
