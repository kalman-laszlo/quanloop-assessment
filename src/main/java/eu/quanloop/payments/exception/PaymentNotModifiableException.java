package eu.quanloop.payments.exception;

import eu.quanloop.payments.domain.PaymentStatus;

import java.util.UUID;

public class PaymentNotModifiableException extends RuntimeException {

    public PaymentNotModifiableException(UUID id, PaymentStatus status) {
        super("Payment " + id + " cannot be modified in status " + status);
    }
}
