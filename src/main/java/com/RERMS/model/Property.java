package com.RERMS.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "properties")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter

public class Property {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private  Type type;

    private Double price;

    @Enumerated(EnumType.STRING)
    private Currency currency;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> amenity;

    private String description;
    private Boolean available = true;

    @Column(updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @OneToOne(mappedBy = "property", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private Location location;

    @OneToMany(mappedBy = "property")
    private List<Booking> booking;

    @ManyToOne
    private User user;

    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL)
    private List<Review> review;

    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<PropertyImage> propertyImage;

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
