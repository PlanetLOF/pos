package org.knnk.pos.inventory.domain;
import jakarta.persistence.*;
import java.time.LocalDate;
import org.knnk.pos.common.domain.StoreScopedEntity;
@Entity @Table(name="purchase_orders")
public class PurchaseOrder extends StoreScopedEntity {
    @Column(name="supplier_name", nullable=false) private String supplierName;
    @Column(nullable=false, length=32) private String status = "DRAFT"; // DRAFT, SUBMITTED, RECEIVED, CANCELLED
    @Column(name="expected_date") private LocalDate expectedDate;
    public String getSupplierName() { return supplierName; } public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public LocalDate getExpectedDate() { return expectedDate; } public void setExpectedDate(LocalDate expectedDate) { this.expectedDate = expectedDate; }
}
