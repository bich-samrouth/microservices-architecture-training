package co.khmer.samrouth.ecommerce.rocketmq.producer;

import org.springframework.messaging.Message;

public interface RocketMQProducer {
    void sendMessage(String topic, String tag, Message<?> message);
}
