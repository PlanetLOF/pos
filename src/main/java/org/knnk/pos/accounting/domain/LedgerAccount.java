package org.knnk.pos.accounting.domain;
import jakarta.persistence.*;
import org.knnk.pos.common.domain.BaseEntity;
@Entity @Table(name="ledger_accounts")
public class LedgerAccount extends BaseEntity {
    @Column(nullable=false, unique=true, length=32) private String code;
    @Column(nullable=false) private String name;
    @Column(nullable=false, length=16) private String type; // ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE
    public String getCode() { return code; } public void setCode(String code) { this.code = code; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getType() { return type; } public void setType(String type) { this.type = type; }
}
