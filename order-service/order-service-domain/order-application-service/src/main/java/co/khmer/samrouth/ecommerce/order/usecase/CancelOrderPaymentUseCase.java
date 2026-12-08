package co.khmer.samrouth.ecommerce.order.usecase;

import co.khmer.samrouth.ecommerce.order.dto.CancelOrderPaymentCommand;
import co.khmer.samrouth.ecommerce.order.dto.CompleteOrderPaymentCommand;
import co.khmer.samrouth.ecommerce.order.entity.Order;
import co.khmer.samrouth.ecommerce.order.event.OrderPaidEvent;
import co.khmer.samrouth.ecommerce.order.excetion.OrderDomainException;
import co.khmer.samrouth.ecommerce.order.port.output.repository.OrderRepository;
import co.khmer.samrouth.ecommerce.order.service.OrderDomainService;
import co.khmer.samrouth.ecommerce.order.valueobject.OrderId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class CancelOrderPaymentUseCase {
    private final OrderRepository orderRepository;
    private final OrderDomainService orderDomainService;

    public void execute(CancelOrderPaymentCommand cancelOrderPaymentCommand) {
        log.info("Cancel order payment: {}", cancelOrderPaymentCommand);
        Order order = orderRepository.findById(new OrderId(UUID.fromString(cancelOrderPaymentCommand.orderId())))
                .orElseThrow(() -> new OrderDomainException("Order could not be found!"));
        orderDomainService.cancelOrder(order, cancelOrderPaymentCommand.failureMessages());
        orderRepository.saveOrder(order);
        log.info("Order with id: {} is cancelled", order.getId().value());
    }

}
