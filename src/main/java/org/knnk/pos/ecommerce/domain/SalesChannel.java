package org.knnk.pos.ecommerce.domain;
import jakarta.persistence.*;
import org.knnk.pos.common.domain.BaseEntity;
@Entity @Table(name="sales_channels")
public class SalesChannel extends BaseEntity {
    @Column(nullable=false, unique=true) private String name;
    @Column(nullable=false, length=32) private String type; // WEB, MARKETPLACE, SOCIAL
    @Column(nullable=false) private boolean active = true;
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getType() { return type; } public void setType(String type) { this.type = type; }
    public boolean isActive() { return active; } public void setActive(boolean active) { this.active = active; }
}
