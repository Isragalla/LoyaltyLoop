package com.loyaltyloop.loyalty.event;

public record RewardCreatedEvent(
        Long rewardId,
        Long customerId,
        Long businessId,
        Long offerId,
        String description
) {
}