package com.RERMS.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table( name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double amount;
    private String currency;
    private String paymentMethod;
    private String phoneNumber;
    private String bankName;
    private String bankAccountNumber;
    private String transactionReference;
    private Date dueDate;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    @Column(nullable = false,updatable = false)
    private LocalDateTime createdAt;

    @OneToOne
    private Booking booking;

    @ManyToOne
    private User user;

    @PrePersist
    protected void onCreate(){
        createdAt = LocalDateTime.now();
    }



}
