package org.knnk.pos.sales.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;
@Entity @Table(name="sale_returns")
public class SaleReturn extends BaseEntity {
    @Column(name="sale_id", nullable=false) private UUID saleId;
    @Column(nullable=false, precision=19, scale=4) private BigDecimal amount;
    @Column(nullable=false) private String reason;
    @Column(name="tax_amount", nullable=false, precision=19, scale=4) private BigDecimal taxAmount = BigDecimal.ZERO;
    @Column(name="shift_id") private UUID shiftId;
    @Column(name="refund_method", length=32) private String refundMethod;
    public UUID getSaleId() { return saleId; } public void setSaleId(UUID saleId) { this.saleId = saleId; }
    public BigDecimal getAmount() { return amount; } public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getReason() { return reason; } public void setReason(String reason) { this.reason = reason; }
    public BigDecimal getTaxAmount() { return taxAmount; } public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    public UUID getShiftId() { return shiftId; } public void setShiftId(UUID shiftId) { this.shiftId = shiftId; }
    public String getRefundMethod() { return refundMethod; } public void setRefundMethod(String refundMethod) { this.refundMethod = refundMethod; }
}
