package com.loyaltyloop.loyalty.repository;

import com.loyaltyloop.loyalty.entity.Reward;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RewardRepository extends JpaRepository<Reward, Long> {

    List<Reward> findByCustomerId(Long customerId);

    List<Reward> findByLoyaltyCardId(Long loyaltyCardId);
}