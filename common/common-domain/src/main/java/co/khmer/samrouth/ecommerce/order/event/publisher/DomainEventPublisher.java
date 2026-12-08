package co.khmer.samrouth.ecommerce.order.event.publisher;

import co.khmer.samrouth.ecommerce.order.event.DomainEvent;

public interface DomainEventPublisher<T extends DomainEvent> {
    void publish(T domainEvent);
}
