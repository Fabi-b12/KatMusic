package com.streaming.KatMusic.service;

import com.streaming.KatMusic.model.Payment;
import com.streaming.KatMusic.model.User;
import com.streaming.KatMusic.repository.PaymentRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepo paymentRepo;

    public Payment createPayment(Payment payment) {
        payment.setPaymentDate(LocalDateTime.now());
        return paymentRepo.save(payment);
    }

    public List<Payment> getPaymentsByUser(User user) {
        return paymentRepo.findByUser(user);
    }

    public List<Payment> getPendingPaymentsByUser(User user) {
        return paymentRepo.findByUserAndStatus(user, "Pending");
    }

    public Payment updatePaymentStatus(Long paymentId, String status) {
        if (paymentId == null) {
            throw new IllegalArgumentException("El ID del pago no puede ser nulo");
        }
        Payment payment = paymentRepo.findById(paymentId).orElse(null);
        if (payment != null) {
            payment.setStatus(status);
            if ("Completed".equals(status)) {
                payment.setExpiryDate(LocalDateTime.now().plusMonths(1));
            }
            paymentRepo.save(payment);
        }
        return payment;
    }

    public boolean processPayment(Payment payment) {
        return Math.random() > 0.1;
    }
}
