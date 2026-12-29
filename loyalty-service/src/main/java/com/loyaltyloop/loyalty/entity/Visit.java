
package com.loyaltyloop.loyalty.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "visits")
public class Visit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "loyalty_card_id", nullable = false)
    private Long loyaltyCardId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "business_id", nullable = false)
    private Long businessId;

    @Column(name = "visited_at", nullable = false)
    private LocalDateTime visitedAt;

    @Column(length = 255)
    private String description;

    public Visit() {
    }

    @PrePersist
    public void prePersist() {
        if (visitedAt == null) {
            visitedAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getLoyaltyCardId() { return loyaltyCardId; }
    public void setLoyaltyCardId(Long loyaltyCardId) { this.loyaltyCardId = loyaltyCardId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Long getBusinessId() { return businessId; }
    public void setBusinessId(Long businessId) { this.businessId = businessId; }

    public LocalDateTime getVisitedAt() { return visitedAt; }
    public void setVisitedAt(LocalDateTime visitedAt) { this.visitedAt = visitedAt; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
