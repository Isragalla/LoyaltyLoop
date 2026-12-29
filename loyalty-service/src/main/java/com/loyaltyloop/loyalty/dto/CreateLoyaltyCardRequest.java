package com.loyaltyloop.loyalty.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateLoyaltyCardRequest(
        @NotNull @Positive Long customerId,
        @NotNull @Positive Long businessId,
        @NotNull @Positive Long offerId
) {}