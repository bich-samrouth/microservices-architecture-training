package co.khmer.samrouth.ecommerce.payment.mapper;

import co.khmer.samrouth.ecommerce.payment.dto.CreatePaymentCommand;
import co.khmer.samrouth.ecommerce.payment.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentDomainMapper {
    @Mapping(source = "orderId", target = "orderId.value")
    @Mapping(source = "customerId", target = "customerId.value")
    @Mapping(source = "price", target = "price.amount")
    @Mapping(source = "paymentId", target = "paymentId.value")
    Payment createPaymentCommandToPayment(CreatePaymentCommand createPaymentCommand);
}