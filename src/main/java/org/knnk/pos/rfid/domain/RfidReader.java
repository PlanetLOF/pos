package org.knnk.pos.rfid.domain;
import jakarta.persistence.*;
import org.knnk.pos.common.domain.StoreScopedEntity;
@Entity @Table(name="rfid_readers")
public class RfidReader extends StoreScopedEntity {
    @Column(nullable=false) private String name;
    @Column(name="serial_number", nullable=false, unique=true) private String serialNumber;
    private String location;
    @Column(nullable=false) private boolean active = true;
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getSerialNumber() { return serialNumber; } public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
    public String getLocation() { return location; } public void setLocation(String location) { this.location = location; }
    public boolean isActive() { return active; } public void setActive(boolean active) { this.active = active; }
}
