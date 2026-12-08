package co.khmer.samrouth.ecommerce.order.messaging.mapper;

import co.khmer.samrouth.ecommerce.order.dto.CancelOrderPaymentCommand;
import co.khmer.samrouth.ecommerce.order.dto.CompleteOrderPaymentCommand;
import co.khmer.samrouth.ecommerce.rocketmq.model.PaymentResponseModel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMessagingMapper {

    CompleteOrderPaymentCommand paymentResponseModelToCompleteOrderPaymentCommand(
            PaymentResponseModel paymentResponseModel
    );

    CancelOrderPaymentCommand paymentResponseModelToCancelOrderPaymentCommand(
            PaymentResponseModel paymentResponseModel
    );
}
