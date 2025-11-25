package com.streaming.KatMusic.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.streaming.KatMusic.model.Payment;
import com.streaming.KatMusic.model.User;
import java.util.List;

public interface PaymentRepo extends JpaRepository<Payment, Long> {
    List<Payment> findByUser(User user);
    List<Payment> findByUserAndStatus(User user, String status);
}
