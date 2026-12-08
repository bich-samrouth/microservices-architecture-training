package co.khmer.samrouth.ecommerce.order.usecase;

import co.khmer.samrouth.ecommerce.order.entity.Business;
import co.khmer.samrouth.ecommerce.order.entity.Order;
import co.khmer.samrouth.ecommerce.order.entity.Product;
import co.khmer.samrouth.ecommerce.order.event.OrderCreatedEvent;
import co.khmer.samrouth.ecommerce.order.excetion.OrderDomainException;
import co.khmer.samrouth.ecommerce.order.port.output.publisher.OrderCreatedMessagePublisher;
import co.khmer.samrouth.ecommerce.order.service.OrderDomainService;
import co.khmer.samrouth.ecommerce.order.valueobject.BusinessId;
import co.khmer.samrouth.ecommerce.order.valueobject.Money;
import co.khmer.samrouth.ecommerce.order.valueobject.ProductId;
import co.khmer.samrouth.ecommerce.order.dto.CreateOrderCommand;
import co.khmer.samrouth.ecommerce.order.dto.CreateOrderResult;
import co.khmer.samrouth.ecommerce.order.mapper.OrderDomainMapper;
import co.khmer.samrouth.ecommerce.order.port.output.repository.BusinessRepository;
import co.khmer.samrouth.ecommerce.order.port.output.repository.CustomerRepository;
import co.khmer.samrouth.ecommerce.order.port.output.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class CreateOrderUseCase {
    private final OrderDomainService orderDomainService;
    private final OrderDomainMapper orderDomainMapper;

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final BusinessRepository businessRepository;

    private final OrderCreatedMessagePublisher orderCreatedMessagePublisher;

    //@Transactional
    public CreateOrderResult execute(CreateOrderCommand createOrderCommand) {
        log.info("executing CreateOrderUseCase: {}", createOrderCommand);

        // Validate customer
        customerRepository.findCustomer(createOrderCommand.customerId())
                .orElseThrow(() -> new OrderDomainException("Could not find customer with ID: " + createOrderCommand.customerId()));

        // Validate business
        List<Product> products = createOrderCommand.items().stream()
                .map(commandOrderItem -> Product.builder()
                        .id(new ProductId(commandOrderItem.productId()))
                        .price(new Money(commandOrderItem.price()))
                        .build())
                .toList();

        Business business = Business.builder()
                .id(new BusinessId(createOrderCommand.businessId()))
                .products(products)
                .build();

        business = businessRepository.findBusiness(business)
                .orElseThrow(() -> new OrderDomainException("Could not find business with ID: " + createOrderCommand.businessId()));

        log.info("Found business: {}", business);

        // Invoke order domain logic
        log.info("Invoke order domain logic: {}", createOrderCommand);
        Order order = orderDomainMapper.createOrderCommandToOrder(createOrderCommand);
        log.info("Order price: {}", order.getPrice().amount());
        log.info("Order street address: {}", order.getDeliveryAddress().street());
        OrderCreatedEvent orderCreatedEvent = orderDomainService.validateAndInitiateOrder(order, business);
        log.info("Order created event: {}", orderCreatedEvent.getOrder().getId());

        // Save order into database
        Order savedOrder = orderRepository.saveOrder(order);
        if (savedOrder == null) {
            throw  new OrderDomainException("Could not save order into database");
        }

        // Publish order created event
        orderCreatedMessagePublisher.publish(orderCreatedEvent);

        return new CreateOrderResult(savedOrder.getId().value());
    }
}


// Insert Update Deleted -> Command -> Transaction
// Select -> Query -> Transaction readonly
// Pattern : CQRS = Command Query Responsibility SegregationL