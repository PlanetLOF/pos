package org.knnk.pos.store.domain;

import jakarta.persistence.*;
import org.knnk.pos.common.domain.StoreScopedEntity;

@Entity
@Table(name = "registers")
public class Register extends StoreScopedEntity {
    @Column(nullable = false, length = 64)
    private String code;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private boolean active = true;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
