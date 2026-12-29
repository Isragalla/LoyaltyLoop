package com.loyaltyloop.notification.dto;

public record RewardCreatedEvent(
        Long rewardId,
        Long customerId,
        Long businessId,
        Long offerId,
        String description
) {
}