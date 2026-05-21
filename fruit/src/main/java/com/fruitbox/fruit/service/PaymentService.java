package com.fruitbox.fruit.service;

import com.fruitbox.fruit.dto.request.UpdatePaymentRequest;
import com.fruitbox.fruit.dto.response.PaymentResponse;
import com.fruitbox.fruit.entity.Payment;
import com.fruitbox.fruit.entity.Subscription;
import com.fruitbox.fruit.entity.User;
import com.fruitbox.fruit.exception.BadRequestException;
import com.fruitbox.fruit.exception.ResourceNotFoundException;
import com.fruitbox.fruit.repository.PaymentRepository;
import com.fruitbox.fruit.repository.SubscriptionRepository;
import com.fruitbox.fruit.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsBySubscription(Long subscriptionId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", "id", subscriptionId));
        return paymentRepository.findBySubscription(subscription).stream()
                .map(PaymentResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<PaymentResponse> getPaymentsByStatus(String status, Pageable pageable) {
        Payment.PaymentStatus paymentStatus = parseStatus(status);
        return paymentRepository.findByPaymentStatusOrderByCreatedAtDesc(paymentStatus, pageable)
                .map(PaymentResponse::fromEntity);
    }

    @Transactional
    public PaymentResponse updateSubscriptionPayment(Long subscriptionId, UpdatePaymentRequest request, String adminEmail) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", "id", subscriptionId));

        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + adminEmail));

        Payment.PaymentStatus status = parseStatus(request.getPaymentStatus());
        Payment.PaymentMethod method = parseMethod(request.getPaymentMethod());

        Payment payment = Payment.builder()
                .subscription(subscription)
                .amount(request.getAmount())
                .paymentMethod(method)
                .paymentStatus(status)
                .notes(request.getNotes())
                .collectedBy(admin)
                .collectionDate(LocalDateTime.now())
                .transactionId("TXN-" + System.currentTimeMillis())
                .build();

        Payment saved = paymentRepository.save(payment);
        log.info("Payment {} recorded for subscription {} by {}", saved.getId(), subscriptionId, adminEmail);
        return PaymentResponse.fromEntity(saved);
    }

    public String getLatestPaymentStatusForSubscription(Subscription subscription) {
        return paymentRepository.findTopBySubscriptionOrderByCreatedAtDesc(subscription)
                .map(p -> PaymentResponse.mapStatusForApi(p.getPaymentStatus()))
                .orElse("PENDING");
    }

    private Payment.PaymentStatus parseStatus(String status) {
        if (status == null) {
            throw new BadRequestException("Payment status is required");
        }
        return switch (status.toUpperCase()) {
            case "PAID", "COMPLETED" -> Payment.PaymentStatus.COMPLETED;
            case "PENDING" -> Payment.PaymentStatus.PENDING;
            case "FAILED" -> Payment.PaymentStatus.FAILED;
            case "REFUNDED" -> Payment.PaymentStatus.REFUNDED;
            default -> throw new BadRequestException("Invalid payment status: " + status);
        };
    }

    private Payment.PaymentMethod parseMethod(String method) {
        if (method == null || method.isBlank()) {
            return Payment.PaymentMethod.CASH;
        }
        return switch (method.toUpperCase()) {
            case "CASH" -> Payment.PaymentMethod.CASH;
            case "CARD" -> Payment.PaymentMethod.CARD;
            case "UPI" -> Payment.PaymentMethod.UPI;
            case "BANK_TRANSFER", "CHEQUE" -> Payment.PaymentMethod.BANK_TRANSFER;
            default -> throw new BadRequestException("Invalid payment method: " + method);
        };
    }
}
