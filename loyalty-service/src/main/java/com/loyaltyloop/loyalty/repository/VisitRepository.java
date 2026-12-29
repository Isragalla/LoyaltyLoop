package com.loyaltyloop.loyalty.repository;

import com.loyaltyloop.loyalty.entity.Visit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    List<Visit> findByLoyaltyCardIdOrderByVisitedAtDesc(Long loyaltyCardId);
}