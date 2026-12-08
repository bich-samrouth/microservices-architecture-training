package co.khmer.samrouth.ecommerce.order.persistence.adapter;

import co.khmer.samrouth.ecommerce.order.entity.Order;
import co.khmer.samrouth.ecommerce.order.persistence.entity.OrderEntity;
import co.khmer.samrouth.ecommerce.order.persistence.mapper.OrderPersistenceMapper;
import co.khmer.samrouth.ecommerce.order.persistence.repository.OrderJpaRepository;
import co.khmer.samrouth.ecommerce.order.port.output.repository.OrderRepository;
import co.khmer.samrouth.ecommerce.order.valueobject.OrderId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepository {
    private final OrderJpaRepository orderJpaRepository;
    private final OrderPersistenceMapper orderPersistenceMapper;

    @Override
    public Order saveOrder(Order order) {
        // Map Order to OrderEntity
        OrderEntity orderEntity = orderPersistenceMapper.orderToOrderEntity(order);

        orderEntity.getOrderAddress().setOrder(orderEntity);
        orderEntity.getItems()
                .forEach(orderItemEntity -> orderItemEntity.setOrder(orderEntity));

        // Save into database
        OrderEntity savedOrderEntity = orderJpaRepository.save(orderEntity);
        // Map OrderEntity to Order
        return orderPersistenceMapper.orderEntityToOrder(savedOrderEntity);
    }

    @Override
    public Optional<Order> findById(OrderId orderId) {
        return orderJpaRepository.findById(orderId.value())
                .map(orderPersistenceMapper::orderEntityToOrder);
    }
}
