package com.RERMS.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "user")
    private List<Payment> payment;

    @OneToMany(mappedBy = "user")
    private List<Booking> booking;

    @OneToMany(mappedBy = "user")
    private List<Property> property;

    @OneToMany(mappedBy = "user")
    private List<Review> review;

    @OneToMany(mappedBy = "user")
    private List<Notification> notification;

    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String password;

    private String profilePicture;

    @Enumerated(EnumType.STRING)
    private Role role = Role.TENANT;

    private Boolean disabled = false;

    @Column (nullable = false, updatable = false )
    private LocalDateTime createdAt;

    @Column (nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate(){
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate(){
        updatedAt = LocalDateTime.now();
    }
}
