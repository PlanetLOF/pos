package org.knnk.pos.sales.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;
@Entity @Table(name="payments")
public class Payment extends BaseEntity {
    @Column(name="sale_id", nullable=false) private UUID saleId;
    @Column(nullable=false, length=32) private String method; // CASH, CARD, GIFT_CARD, STORE_CREDIT
    @Column(nullable=false, precision=19, scale=4) private BigDecimal amount;
    @Column(nullable=false, length=3) private String currency = "USD";
    @Column(length=128) private String reference;
    @Column(nullable=false, length=32) private String status = "CAPTURED";
    @Column(name="provider_reference", length=128) private String providerReference;
    @Column(name="gateway_key", length=128) private String gatewayKey;
    public UUID getSaleId() { return saleId; } public void setSaleId(UUID saleId) { this.saleId = saleId; }
    public String getMethod() { return method; } public void setMethod(String method) { this.method = method; }
    public BigDecimal getAmount() { return amount; } public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; } public void setCurrency(String currency) { this.currency = currency; }
    public String getReference() { return reference; } public void setReference(String reference) { this.reference = reference; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getProviderReference() { return providerReference; } public void setProviderReference(String providerReference) { this.providerReference = providerReference; }
    public String getGatewayKey() { return gatewayKey; } public void setGatewayKey(String gatewayKey) { this.gatewayKey = gatewayKey; }
}
