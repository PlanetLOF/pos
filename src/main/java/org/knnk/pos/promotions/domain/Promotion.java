package org.knnk.pos.promotions.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import org.knnk.pos.common.domain.StoreScopedEntity;
@Entity @Table(name="promotions")
public class Promotion extends StoreScopedEntity {
    @Column(nullable=false) private String name;
    @Column(nullable=false, length=32) private String type; // PERCENT_OFF, AMOUNT_OFF, BUNDLE
    @Column(nullable=false, precision=19, scale=4) private BigDecimal value;
    @Column(name="starts_at") private OffsetDateTime startsAt;
    @Column(name="ends_at") private OffsetDateTime endsAt;
    @Column(nullable=false) private boolean active = true;
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getType() { return type; } public void setType(String type) { this.type = type; }
    public BigDecimal getValue() { return value; } public void setValue(BigDecimal value) { this.value = value; }
    public OffsetDateTime getStartsAt() { return startsAt; } public void setStartsAt(OffsetDateTime startsAt) { this.startsAt = startsAt; }
    public OffsetDateTime getEndsAt() { return endsAt; } public void setEndsAt(OffsetDateTime endsAt) { this.endsAt = endsAt; }
    public boolean isActive() { return active; } public void setActive(boolean active) { this.active = active; }
}
