package com.bookworm.payment.service;

import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.order.entity.Order;
import com.bookworm.order.repository.OrderRepository;
import com.bookworm.payment.dto.PaymentRequest;
import com.bookworm.payment.dto.PaymentResponse;
import com.bookworm.payment.entity.Payment;
import com.bookworm.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public PaymentResponse processPayment(UUID userId, PaymentRequest request) {
        Order order = orderRepository.findByIdAndUserId(request.getOrderId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + request.getOrderId()));

        // Simulate payment — always succeeds for VISA test card, fails for specific test trigger
        boolean success = simulatePayment(request);
        String status = success ? "SUCCESS" : "FAILED";
        String ref = "SIM-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Payment payment = Payment.builder()
                .orderId(order.getId())
                .method(request.getMethod())
                .status(status)
                .amount(order.getTotalAmount())
                .transactionReference(ref)
                .processedAt(OffsetDateTime.now())
                .build();
        Payment saved = paymentRepository.save(payment);

        // Advance order status on success
        if (success) {
            order.setStatus("PROCESSING");
            orderRepository.save(order);
        }

        log.info("Payment {} for order {} status={}", ref, order.getOrderNumber(), status);
        return PaymentResponse.builder()
                .paymentId(saved.getId())
                .orderId(saved.getOrderId())
                .status(saved.getStatus())
                .transactionReference(saved.getTransactionReference())
                .amount(saved.getAmount())
                .processedAt(saved.getProcessedAt())
                .build();
    }

    private boolean simulatePayment(PaymentRequest req) {
        // Fail only on the special test card number "4000000000000002"
        if (req.getCardDetails() != null) {
            String cardNum = req.getCardDetails().getCardNumber();
            if (cardNum != null && cardNum.replace(" ", "").equals("4000000000000002")) return false;
        }
        return true;
    }
}
