package org.knnk.pos.sales.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;
import org.knnk.pos.common.domain.StoreScopedEntity;
@Entity @Table(name="sales")
public class Sale extends StoreScopedEntity {
    @Column(name="register_id") private UUID registerId;
    @Column(name="employee_id") private UUID employeeId;
    @Column(name="customer_id") private UUID customerId;
    @Column(name="shift_id") private UUID shiftId;
    @Column(nullable=false, length=32) private String status = "OPEN"; // OPEN, COMPLETED, VOIDED, RETURNED
    @Column(name="total_amount", nullable=false, precision=19, scale=4) private BigDecimal totalAmount = BigDecimal.ZERO;
    @Column(nullable=false, length=3) private String currency = "USD";
    public UUID getRegisterId() { return registerId; } public void setRegisterId(UUID registerId) { this.registerId = registerId; }
    public UUID getEmployeeId() { return employeeId; } public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
    public UUID getCustomerId() { return customerId; } public void setCustomerId(UUID customerId) { this.customerId = customerId; }
    public UUID getShiftId() { return shiftId; } public void setShiftId(UUID shiftId) { this.shiftId = shiftId; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public BigDecimal getTotalAmount() { return totalAmount; } public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getCurrency() { return currency; } public void setCurrency(String currency) { this.currency = currency; }
}
