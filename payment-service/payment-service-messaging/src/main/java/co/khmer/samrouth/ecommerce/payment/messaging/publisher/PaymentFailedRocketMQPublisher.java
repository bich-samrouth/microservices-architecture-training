package co.khmer.samrouth.ecommerce.payment.messaging.publisher;

import co.khmer.samrouth.ecommerce.payment.event.PaymentFailedEvent;
import co.khmer.samrouth.ecommerce.payment.messaging.mapper.PaymentMessagingMapper;
import co.khmer.samrouth.ecommerce.payment.port.output.message.PaymentFailedMessagePublisher;
import co.khmer.samrouth.ecommerce.rocketmq.model.PaymentResponseModel;
import co.khmer.samrouth.ecommerce.rocketmq.producer.RocketMQProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageConst;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentFailedRocketMQPublisher implements PaymentFailedMessagePublisher {

    private final PaymentMessagingMapper paymentMessagingMapper;
    private final RocketMQProducer rocketMQProducer;

    @Override
    public void publish(PaymentFailedEvent domainEvent) {
        PaymentResponseModel paymentResponseModel = paymentMessagingMapper.toPaymentResponseModel(domainEvent);
        log.info("Publishing payment failed event for order ID: {}", paymentResponseModel);
        Message<PaymentResponseModel> msgPayload = MessageBuilder.withPayload(paymentResponseModel)
                .setHeader(MessageConst.PROPERTY_TAGS, "failed")
                .setHeader(MessageConst.PROPERTY_KEYS, paymentResponseModel.paymentId())
                .build();
        rocketMQProducer.sendMessage("ecommerce_payment", "failed", msgPayload);
    }
}
