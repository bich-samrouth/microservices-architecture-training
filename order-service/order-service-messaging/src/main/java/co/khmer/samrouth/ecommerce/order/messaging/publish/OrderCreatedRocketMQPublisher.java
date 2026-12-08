package co.khmer.samrouth.ecommerce.order.messaging.publish;

import co.khmer.samrouth.ecommerce.order.event.OrderCreatedEvent;
import co.khmer.samrouth.ecommerce.order.port.output.publisher.OrderCreatedMessagePublisher;
import co.khmer.samrouth.ecommerce.rocketmq.model.PaymentOrderStatus;
import co.khmer.samrouth.ecommerce.rocketmq.model.PaymentRequestModel;
import co.khmer.samrouth.ecommerce.rocketmq.producer.RocketMQProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageConst;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
@Slf4j
public class OrderCreatedRocketMQPublisher implements OrderCreatedMessagePublisher {

    private final RocketMQProducer rocketMQProducer;

    @Override
    public void publish(OrderCreatedEvent domainEvent) {
        String orderId = domainEvent.getOrder().getId().value().toString();
        log.info("Publishing order created event for order id: {}", orderId);

        PaymentRequestModel paymentRequestModel = PaymentRequestModel.builder()
                .orderId(orderId)
                .customerId(domainEvent.getOrder().getCustomerId().value().toString())
                .price(domainEvent.getOrder().getPrice().amount())
                .paymentOrderStatus(PaymentOrderStatus.PENDING)
                .build();

        Message<PaymentRequestModel> message = MessageBuilder.withPayload(paymentRequestModel)
                .setHeader(MessageConst.PROPERTY_TAGS,"created")
                .setHeader(MessageConst.PROPERTY_KEYS, orderId)
                .build();

        rocketMQProducer.sendMessage("ecommerce_order","created", message);
    }
}
