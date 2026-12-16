package org.knnk.pos.catalog.domain;
import jakarta.persistence.*;
import org.knnk.pos.common.domain.BaseEntity;

@Entity
@Table(name = "products")
public class Product extends BaseEntity {
    @Column(nullable = false, unique = true, length = 64)
    private String sku;
    @Column(nullable = false)
    private String name;
    private String description;
    @Column(nullable = false)
    private boolean active = true;
    public String getSku() { return sku; } public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public boolean isActive() { return active; } public void setActive(boolean active) { this.active = active; }
}
