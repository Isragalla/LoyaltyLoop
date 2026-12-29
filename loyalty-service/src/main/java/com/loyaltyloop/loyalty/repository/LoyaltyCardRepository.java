package com.loyaltyloop.loyalty.repository;

import com.loyaltyloop.loyalty.entity.LoyaltyCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoyaltyCardRepository extends JpaRepository<LoyaltyCard, Long> {

    Optional<LoyaltyCard> findByCustomerIdAndBusinessIdAndOfferId(
            Long customerId, Long businessId, Long offerId);

    List<LoyaltyCard> findByCustomerId(Long customerId);

    List<LoyaltyCard> findByBusinessId(Long businessId);
}