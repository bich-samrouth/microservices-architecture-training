package co.khmer.samrouth.ecommerce.payment.port.output.message;

import co.khmer.samrouth.ecommerce.order.event.publisher.DomainEventPublisher;
import co.khmer.samrouth.ecommerce.payment.event.PaymentCancelledEvent;

public interface PaymentCancelledMessagePublisher extends DomainEventPublisher<PaymentCancelledEvent> {
}
