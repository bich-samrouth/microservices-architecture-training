package co.khmer.samrouth.ecommerce.order.port.output.repository;

import co.khmer.samrouth.ecommerce.order.entity.Order;
import co.khmer.samrouth.ecommerce.order.valueobject.OrderId;

import java.util.Optional;

public interface OrderRepository {
    Order saveOrder(Order order);
    Optional<Order> findById(OrderId orderId);
}
