package co.khmer.samrouth.ecommerce.payment.exception;


import co.khmer.samrouth.ecommerce.order.exception.DomainException;

public class PaymentNotFoundException extends DomainException {

    public PaymentNotFoundException(String message) {
        super(message);
    }

    public PaymentNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
