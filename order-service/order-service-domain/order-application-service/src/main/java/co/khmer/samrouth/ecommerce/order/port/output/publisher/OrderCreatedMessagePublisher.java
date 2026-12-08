package co.khmer.samrouth.ecommerce.order.port.output.publisher;

import co.khmer.samrouth.ecommerce.order.event.OrderCreatedEvent;
import co.khmer.samrouth.ecommerce.order.event.publisher.DomainEventPublisher;

public interface OrderCreatedMessagePublisher extends DomainEventPublisher<OrderCreatedEvent> {

}
