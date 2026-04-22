package eu.quanloop.payments.mapper;

import eu.quanloop.payments.domain.Payment;
import eu.quanloop.payments.domain.PaymentStatus;
import eu.quanloop.payments.dto.CreatePaymentRequest;
import eu.quanloop.payments.dto.PaymentResponse;
import eu.quanloop.payments.dto.UpdatePaymentRequest;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class PaymentMapper {

    public Payment toNewEntity(CreatePaymentRequest req) {
        return new Payment(
                UUID.randomUUID(),
                req.amount(),
                req.currency(),
                req.debtorAccount(),
                req.creditorAccount(),
                PaymentStatus.CREATED,
                Instant.now()
        );
    }

    public void applyUpdate(Payment entity, UpdatePaymentRequest req) {
        entity.setAmount(req.amount());
        entity.setCurrency(req.currency());
        entity.setDebtorAccount(req.debtorAccount());
        entity.setCreditorAccount(req.creditorAccount());
    }

    public PaymentResponse toResponse(Payment entity) {
        return new PaymentResponse(
                entity.getId(),
                entity.getAmount(),
                entity.getCurrency(),
                entity.getDebtorAccount(),
                entity.getCreditorAccount(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }
}
