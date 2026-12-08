package co.khmer.samrouth.ecommerce.payment.port.input.message;

import co.khmer.samrouth.ecommerce.payment.dto.CreatePaymentCommand;

public interface PaymentRequestMessageListener {
    void completePayment(CreatePaymentCommand createPaymentCommand);
    void cancelPayment(CreatePaymentCommand cancelPaymentCommand);
}
