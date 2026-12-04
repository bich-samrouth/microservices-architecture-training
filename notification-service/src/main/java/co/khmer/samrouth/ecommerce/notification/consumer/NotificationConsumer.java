package co.khmer.samrouth.ecommerce.notification.consumer;

import co.khmer.samrouth.ecommerce.notification.dto.NotificationDto;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@RocketMQMessageListener(
        topic = "ecommerce_notification",
        consumerGroup = "${spring.application.name}-group"
)
@Component
@Slf4j
public class NotificationConsumer implements RocketMQListener<NotificationDto> {
    @Override
    public void onMessage(NotificationDto message) {
        log.info("Received notification: {} = {}", message.getKey(),message.getMessages());
    }
}
