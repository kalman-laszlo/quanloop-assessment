package eu.quanloop.payments.service;

import eu.quanloop.payments.domain.Payment;
import eu.quanloop.payments.domain.PaymentStatus;
import eu.quanloop.payments.dto.CreatePaymentRequest;
import eu.quanloop.payments.dto.PaymentResponse;
import eu.quanloop.payments.dto.UpdatePaymentRequest;
import eu.quanloop.payments.exception.InvalidStatusTransitionException;
import eu.quanloop.payments.exception.PaymentNotFoundException;
import eu.quanloop.payments.exception.PaymentNotModifiableException;
import eu.quanloop.payments.mapper.PaymentMapper;
import eu.quanloop.payments.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository repository;
    private final PaymentMapper mapper;

    public PaymentService(PaymentRepository repository, PaymentMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public PaymentResponse create(CreatePaymentRequest request) {
        Payment saved = repository.save(mapper.toNewEntity(request));
        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getById(UUID id) {
        return mapper.toResponse(loadOrThrow(id));
    }

    @Transactional
    public PaymentResponse update(UUID id, UpdatePaymentRequest request) {
        Payment payment = loadOrThrow(id);
        if (payment.getStatus() != PaymentStatus.CREATED) {
            throw new PaymentNotModifiableException(id, payment.getStatus());
        }
        mapper.applyUpdate(payment, request);
        return mapper.toResponse(payment);
    }

    @Transactional
    public void delete(UUID id) {
        Payment payment = loadOrThrow(id);
        if (payment.getStatus() != PaymentStatus.CREATED) {
            throw new PaymentNotModifiableException(id, payment.getStatus());
        }
        repository.delete(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> list() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public PaymentResponse markCompleted(UUID id) {
        return transition(id, PaymentStatus.COMPLETED);
    }

    @Transactional
    public PaymentResponse markFailed(UUID id) {
        return transition(id, PaymentStatus.FAILED);
    }

    private PaymentResponse transition(UUID id, PaymentStatus target) {
        Payment payment = loadOrThrow(id);
        if (payment.getStatus() != PaymentStatus.CREATED) {
            throw new InvalidStatusTransitionException(id, payment.getStatus(), target);
        }
        payment.setStatus(target);
        return mapper.toResponse(payment);
    }

    private Payment loadOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new PaymentNotFoundException(id));
    }
}
