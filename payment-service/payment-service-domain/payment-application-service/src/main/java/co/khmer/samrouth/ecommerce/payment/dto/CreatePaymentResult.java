package co.khmer.samrouth.ecommerce.payment.dto;

import co.khmer.samrouth.ecommerce.order.valueobject.PaymentStatus;

import java.util.UUID;

public record CreatePaymentResult(
        UUID paymentId,
        PaymentStatus paymentStatus
) {
}
