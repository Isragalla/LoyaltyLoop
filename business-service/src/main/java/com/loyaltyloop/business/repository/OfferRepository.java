
package com.loyaltyloop.business.repository;

import com.loyaltyloop.business.entity.Offer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OfferRepository extends JpaRepository<Offer, Long> {

    List<Offer> findByBusinessId(Long businessId);

    List<Offer> findByBusinessIdAndActiveTrue(Long businessId);
}
