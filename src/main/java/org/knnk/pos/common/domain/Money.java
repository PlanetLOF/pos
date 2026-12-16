package org.knnk.pos.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Embeddable
public record Money(
        @NotNull @Column(name = "amount", precision = 19, scale = 4) BigDecimal amount,
        @NotBlank @Column(name = "currency", length = 3) String currency) {

    public static Money of(BigDecimal amount, String currency) {
        return new Money(amount, currency);
    }

    public static Money zero(String currency) {
        return new Money(BigDecimal.ZERO, currency);
    }
}
