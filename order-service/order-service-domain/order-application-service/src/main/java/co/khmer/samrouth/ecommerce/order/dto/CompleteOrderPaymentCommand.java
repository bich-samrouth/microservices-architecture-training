package co.khmer.samrouth.ecommerce.order.dto;

import co.khmer.samrouth.ecommerce.order.valueobject.PaymentStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Builder
public record CompleteOrderPaymentCommand(
        String paymentId,
        String orderId,
        String customerId,
        BigDecimal price,
        PaymentStatus paymentStatus,
        Instant createdAt,
        List<String> failureMessages
) {
}