package com.RERMS.service;

import com.RERMS.model.Payment;
import com.RERMS.model.TransactionStatus;
import com.RERMS.model.User;
import com.RERMS.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    public Payment createPayment(Payment payment) {
        payment.setStatus(TransactionStatus.PENDING);
        return paymentRepository.save(payment);
    }

    public Optional<Payment> findById(Long id) {
        return paymentRepository.findById(id);
    }

    public List<Payment> findByUser(User user) {
        return paymentRepository.findByUser(user);
    }

    public List<Payment> findByStatus(TransactionStatus status) {
        return paymentRepository.findByStatus(status);
    }

    public List<Payment> findByUserAndStatus(User user, TransactionStatus status) {
        return paymentRepository.findByUserAndStatus(user, status);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Payment updatePayment(Payment payment) {
        return paymentRepository.save(payment);
    }

    public void deletePayment(Long id) {
        paymentRepository.deleteById(id);
    }

    public void markAsCompleted(Long paymentId) {
        Optional<Payment> payment = paymentRepository.findById(paymentId);
        if (payment.isPresent()) {
            payment.get().setStatus(TransactionStatus.COMPLETED);
            paymentRepository.save(payment.get());
        }
    }

    public void markAsFailed(Long paymentId) {
        Optional<Payment> payment = paymentRepository.findById(paymentId);
        if (payment.isPresent()) {
            payment.get().setStatus(TransactionStatus.FAILED);
            paymentRepository.save(payment.get());
        }
    }
}

