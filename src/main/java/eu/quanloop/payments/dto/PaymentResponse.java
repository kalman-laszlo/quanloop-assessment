package eu.quanloop.payments.dto;

import eu.quanloop.payments.domain.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        BigDecimal amount,
        String currency,
        String debtorAccount,
        String creditorAccount,
        PaymentStatus status,
        Instant createdAt
) {
}
