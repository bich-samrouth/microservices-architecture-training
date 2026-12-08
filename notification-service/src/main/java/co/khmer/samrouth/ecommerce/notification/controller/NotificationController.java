package co.khmer.samrouth.ecommerce.notification.controller;

import co.khmer.samrouth.ecommerce.notification.dto.NotificationDto;
import co.khmer.samrouth.ecommerce.rocketmq.producer.RocketMQProducer;
import lombok.RequiredArgsConstructor;
import org.apache.rocketmq.common.message.MessageConst;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final RocketMQProducer rocketMQProducer;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public NotificationDto sendNotification(@RequestBody  NotificationDto notificationDto) {
        notificationDto.setKey(UUID.randomUUID().toString());

        Message<NotificationDto> message = MessageBuilder.withPayload(notificationDto)
                .setHeader(MessageConst.PROPERTY_KEYS, notificationDto.getKey())
                .setHeader(MessageConst.PROPERTY_TAGS, "created")
                .build();
        rocketMQProducer.sendMessage("ecommerce_notification", "created",
                message);
        return notificationDto;
    }
}
