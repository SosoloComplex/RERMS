package com.RERMS.repository;

import com.RERMS.model.Payment;
import com.RERMS.model.TransactionStatus;
import com.RERMS.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByUser(User user);
    List<Payment> findByStatus(TransactionStatus status);
    List<Payment> findByUserAndStatus(User user, TransactionStatus status);
}

