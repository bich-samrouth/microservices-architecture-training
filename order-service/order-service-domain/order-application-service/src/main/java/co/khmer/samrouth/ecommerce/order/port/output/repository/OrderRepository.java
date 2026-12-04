package co.khmer.samrouth.ecommerce.order.port.output.repository;

import co.khmer.samrouth.ecommerce.order.entity.Order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    Order saveOrder(Order order);
}
