package eu.quanloop.payments.web;

import eu.quanloop.payments.dto.CreatePaymentRequest;
import eu.quanloop.payments.dto.PaymentResponse;
import eu.quanloop.payments.dto.UpdatePaymentRequest;
import eu.quanloop.payments.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> create(@Valid @RequestBody CreatePaymentRequest request) {
        PaymentResponse created = service.create(request);
        return ResponseEntity
                .created(URI.create("/payments/" + created.id()))
                .body(created);
    }

    @GetMapping("/{id}")
    public PaymentResponse get(@PathVariable UUID id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public PaymentResponse update(@PathVariable UUID id,
                                  @Valid @RequestBody UpdatePaymentRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }

    @GetMapping
    public List<PaymentResponse> list() {
        return service.list();
    }

    @PostMapping("/{id}/complete")
    public PaymentResponse complete(@PathVariable UUID id) {
        return service.markCompleted(id);
    }

    @PostMapping("/{id}/fail")
    public PaymentResponse fail(@PathVariable UUID id) {
        return service.markFailed(id);
    }
}
