package org.knnk.pos.tax.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import org.knnk.pos.common.domain.BaseEntity;

@Entity
@Table(name = "tax_rates")
public class TaxRate extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false, precision = 7, scale = 4)
    private BigDecimal rate; // e.g. 0.0800 for 8%

    @Column(nullable = false)
    private boolean active = true;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getRate() { return rate; }
    public void setRate(BigDecimal rate) { this.rate = rate; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
