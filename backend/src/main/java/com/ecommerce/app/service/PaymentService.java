package com.ecommerce.app.service;

import com.ecommerce.app.exception.*;
import com.ecommerce.app.model.*;
import com.ecommerce.app.repository.*;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.*;
import com.stripe.net.Webhook;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.RefundCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Value("${app.stripe.webhook-secret}")
    private String webhookSecret;

    @Transactional
    public String createPaymentIntent(Long orderId) throws StripeException {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

        Payment existingPayment = paymentRepository.findByOrderId(orderId).orElse(null);
        if (existingPayment != null && existingPayment.getStatus() == Payment.PaymentStatus.COMPLETED) {
            throw new BadRequestException("Order is already paid");
        }

        long amountInPaise = order.getTotalAmount().multiply(BigDecimal.valueOf(100)).longValue();

        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amountInPaise)
                .setCurrency("inr")
                .putMetadata("orderId", orderId.toString())
                .putMetadata("orderNumber", order.getOrderNumber())
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder().setEnabled(true).build())
                .build();

        PaymentIntent intent = PaymentIntent.create(params);

        Payment payment = existingPayment != null ? existingPayment : new Payment();
        payment.setOrder(order);
        payment.setStripePaymentIntentId(intent.getId());
        payment.setAmount(order.getTotalAmount());
        payment.setCurrency("INR");
        payment.setStatus(Payment.PaymentStatus.PENDING);
        paymentRepository.save(payment);

        return intent.getClientSecret();
    }

    @Transactional
    public void handleWebhook(String payload, String sigHeader) {
        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
        } catch (SignatureVerificationException e) {
            throw new BadRequestException("Invalid webhook signature");
        }

        if ("payment_intent.succeeded".equals(event.getType())) {
            PaymentIntent intent = (PaymentIntent) event.getDataObjectDeserializer().getObject().orElse(null);
            if (intent != null) {
                Payment payment = paymentRepository.findByStripePaymentIntentId(intent.getId()).orElse(null);
                if (payment != null) {
                    payment.setStatus(Payment.PaymentStatus.COMPLETED);
                    payment.setStripeChargeId(intent.getLatestCharge());
                    payment.setPaymentMethod(intent.getPaymentMethodTypes().isEmpty() ? "card" : intent.getPaymentMethodTypes().get(0));
                    paymentRepository.save(payment);

                    Order order = payment.getOrder();
                    order.setStatus(Order.OrderStatus.CONFIRMED);
                    orderRepository.save(order);
                }
            }
        } else if ("payment_intent.payment_failed".equals(event.getType())) {
            PaymentIntent intent = (PaymentIntent) event.getDataObjectDeserializer().getObject().orElse(null);
            if (intent != null) {
                Payment payment = paymentRepository.findByStripePaymentIntentId(intent.getId()).orElse(null);
                if (payment != null) {
                    payment.setStatus(Payment.PaymentStatus.FAILED);
                    paymentRepository.save(payment);
                }
            }
        }
    }

    @Transactional
    public void refundPayment(Long orderId, String reason) throws StripeException {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order: " + orderId));

        if (payment.getStatus() != Payment.PaymentStatus.COMPLETED) {
            throw new BadRequestException("Payment is not completed, cannot refund");
        }

        RefundCreateParams params = RefundCreateParams.builder()
                .setPaymentIntent(payment.getStripePaymentIntentId())
                .setReason(RefundCreateParams.Reason.REQUESTED_BY_CUSTOMER)
                .build();

        Refund refund = Refund.create(params);

        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        payment.setRefundId(refund.getId());
        payment.setRefundAmount(payment.getAmount());
        payment.setRefundReason(reason);
        paymentRepository.save(payment);
    }
}
