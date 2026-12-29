package com.loyaltyloop.loyalty.dto;

import jakarta.validation.constraints.Size;

public record RegisterVisitRequest(
        @Size(max = 255) String description
) {}