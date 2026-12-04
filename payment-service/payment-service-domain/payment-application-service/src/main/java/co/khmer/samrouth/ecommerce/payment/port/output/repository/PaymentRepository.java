package co.khmer.samrouth.ecommerce.payment.port.output.repository;

import co.khmer.samrouth.ecommerce.payment.entity.Payment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {

    Payment save(Payment payment);
    Optional<Payment> findByOrderId(UUID orderId);
}
