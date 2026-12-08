package co.khmer.samrouth.ecommerce.payment.usecase;

import co.khmer.samrouth.ecommerce.payment.dto.CreatePaymentCommand;
import co.khmer.samrouth.ecommerce.payment.entity.CreditEntry;
import co.khmer.samrouth.ecommerce.payment.entity.CreditHistory;
import co.khmer.samrouth.ecommerce.payment.entity.Payment;
import co.khmer.samrouth.ecommerce.payment.event.PaymentCancelledEvent;
import co.khmer.samrouth.ecommerce.payment.event.PaymentCompletedEvent;
import co.khmer.samrouth.ecommerce.payment.event.PaymentEvent;
import co.khmer.samrouth.ecommerce.payment.event.PaymentFailedEvent;
import co.khmer.samrouth.ecommerce.payment.exception.PaymentDomainException;
import co.khmer.samrouth.ecommerce.payment.mapper.PaymentDomainMapper;
import co.khmer.samrouth.ecommerce.payment.port.output.message.PaymentCancelledMessagePublisher;
import co.khmer.samrouth.ecommerce.payment.port.output.message.PaymentCompletedMessagePublisher;
import co.khmer.samrouth.ecommerce.payment.port.input.message.PaymentRequestMessageListener;
import co.khmer.samrouth.ecommerce.payment.port.output.message.PaymentFailedMessagePublisher;
import co.khmer.samrouth.ecommerce.payment.port.output.repository.CreditEntryRepository;
import co.khmer.samrouth.ecommerce.payment.port.output.repository.CreditHistoryRepository;
import co.khmer.samrouth.ecommerce.payment.port.output.repository.PaymentRepository;
import co.khmer.samrouth.ecommerce.payment.service.PaymentDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentUseCase implements PaymentRequestMessageListener {
    private final PaymentDomainService paymentDomainService;
    private final PaymentDomainMapper paymentDomainMapper;
    private final CreditEntryRepository creditEntryRepository;
    private final CreditHistoryRepository creditHistoryRepository;
    private final PaymentRepository paymentRepository;

    private final PaymentCompletedMessagePublisher paymentCompletedMessagePublisher;
    private final PaymentCancelledMessagePublisher paymentCancelledMessagePublisher;
    private final PaymentFailedMessagePublisher paymentFailedMessagePublisher;

    @Override
    public void completePayment(CreatePaymentCommand createPaymentCommand) {
        log.info("Start completePayment use case with orderId: {}", createPaymentCommand.orderId());

        Payment payment = paymentDomainMapper.createPaymentCommandToPayment(createPaymentCommand);

        CreditEntry creditEntry = creditEntryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit entry not found for customer"));

        List<CreditHistory> creditHistories = creditHistoryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit history not found for customer"));

        creditHistories.forEach(creditHistory -> log.info("Credit {} history: {}",
                creditHistory.getTransactionType(),
                creditHistory.getAmount().amount()));

        List<String> failureMessages = new ArrayList<>();
        PaymentEvent paymentEvent = paymentDomainService.validateAndInitiatePayment(payment, creditEntry,
                creditHistories, failureMessages);
        log.info("Payment event: {}", paymentEvent);

        // start saving into database
        paymentRepository.save(payment);
        if (failureMessages.isEmpty()) {
            creditEntryRepository.save(creditEntry);
            creditHistoryRepository.save(creditHistories.getLast());
        }

        // start publishing event into message broker
        publishEvent(paymentEvent);
    }


    @Override
    public void cancelPayment(CreatePaymentCommand cancelPaymentCommand) {
        log.info("Start cancelPayment use case with orderId: {}", cancelPaymentCommand.orderId());

        Payment payment = paymentRepository.findByOrderId(cancelPaymentCommand.orderId())
                .orElseThrow(() -> new PaymentDomainException("Payment not found for orderId: " + cancelPaymentCommand.orderId()));

        CreditEntry creditEntry = creditEntryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit entry not found for customer"));

        List<CreditHistory> creditHistories = creditHistoryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit history not found for customer"));

        List<String> failureMessages = new ArrayList<>();

        PaymentEvent paymentEvent = paymentDomainService.validateAndCancelPayment(payment, creditEntry, creditHistories, failureMessages);
        log.info("Payment event: {}", paymentEvent);

        // start saving into database
        paymentRepository.save(payment);
        if (failureMessages.isEmpty()) {
            creditEntryRepository.save(creditEntry);
            creditHistoryRepository.save(creditHistories.getLast());
        }

        // start publishing event into message broker
        publishEvent(paymentEvent);
    }


    private void publishEvent(PaymentEvent paymentEvent) {
        switch (paymentEvent) {
            case PaymentCompletedEvent completedEvent -> paymentCompletedMessagePublisher.publish(completedEvent);
            case PaymentCancelledEvent cancelledEvent -> paymentCancelledMessagePublisher.publish(cancelledEvent);
            case PaymentFailedEvent failedEvent -> paymentFailedMessagePublisher.publish(failedEvent);
            default -> throw new PaymentDomainException("Unknown payment event type: " + paymentEvent.getClass().getName());
        }
    }
}
