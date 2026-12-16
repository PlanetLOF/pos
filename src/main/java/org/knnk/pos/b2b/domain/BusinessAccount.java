package org.knnk.pos.b2b.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import org.knnk.pos.common.domain.BaseEntity;
@Entity @Table(name="business_accounts")
public class BusinessAccount extends BaseEntity {
    @Column(nullable=false) private String companyName;
    @Column(name="tax_id") private String taxId;
    @Column(name="credit_limit", precision=19, scale=4) private BigDecimal creditLimit = BigDecimal.ZERO;
    @Column(name="payment_terms_days") private int paymentTermsDays = 30;
    @Column(nullable=false) private boolean active = true;
    public String getCompanyName() { return companyName; } public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getTaxId() { return taxId; } public void setTaxId(String taxId) { this.taxId = taxId; }
    public BigDecimal getCreditLimit() { return creditLimit; } public void setCreditLimit(BigDecimal creditLimit) { this.creditLimit = creditLimit; }
    public int getPaymentTermsDays() { return paymentTermsDays; } public void setPaymentTermsDays(int paymentTermsDays) { this.paymentTermsDays = paymentTermsDays; }
    public boolean isActive() { return active; } public void setActive(boolean active) { this.active = active; }
}
