package co.khmer.samrouth.ecommerce.payment.dto;

import co.khmer.samrouth.ecommerce.rocketmq.model.PaymentOrderStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record CreatePaymentCommand(
        UUID paymentId,
        UUID orderId,
        UUID customerId,
        BigDecimal price,
        PaymentOrderStatus paymentOrderStatus
) {
}
