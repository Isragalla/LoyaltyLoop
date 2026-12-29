package com.loyaltyloop.loyalty.dto;

import java.time.LocalDateTime;

public record LoyaltyCardResponse(
        Long id,
        Long customerId,
        Long businessId,
        Long offerId,
        Integer visitsCount,
        String status,
        LocalDateTime createdAt
) {}