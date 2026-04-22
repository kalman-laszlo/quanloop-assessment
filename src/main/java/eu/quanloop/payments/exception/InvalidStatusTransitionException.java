package eu.quanloop.payments.exception;

import eu.quanloop.payments.domain.PaymentStatus;

import java.util.UUID;

public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(UUID id, PaymentStatus from, PaymentStatus to) {
        super("Payment " + id + " cannot transition from " + from + " to " + to);
    }
}
