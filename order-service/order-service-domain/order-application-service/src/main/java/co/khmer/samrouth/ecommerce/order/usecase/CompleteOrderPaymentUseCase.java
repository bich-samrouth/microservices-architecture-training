package co.khmer.samrouth.ecommerce.order.usecase;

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
public class CompleteOrderPaymentUseCase {

    private final OrderRepository orderRepository;
    private final OrderDomainService orderDomainService;

    public void execute(CompleteOrderPaymentCommand completeOrderPaymentCommand) {
        log.info("Complete order payment");
        Order order = orderRepository.findById(new OrderId(UUID.fromString(completeOrderPaymentCommand.orderId())))
                .orElseThrow(() -> new OrderDomainException("Order could not be found!"));
        OrderPaidEvent orderPaidEvent = orderDomainService.payOrder(order);
        log.info("Order paid event: {}", orderPaidEvent);
        orderRepository.saveOrder(order);
    }

}