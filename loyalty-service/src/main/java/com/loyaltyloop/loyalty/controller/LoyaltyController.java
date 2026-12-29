package com.loyaltyloop.loyalty.controller;

import com.loyaltyloop.loyalty.dto.CreateLoyaltyCardRequest;
import com.loyaltyloop.loyalty.dto.LoyaltyCardResponse;
import com.loyaltyloop.loyalty.dto.RegisterVisitRequest;
import com.loyaltyloop.loyalty.service.LoyaltyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loyalty")
public class LoyaltyController {

    private final LoyaltyService loyaltyService;

    public LoyaltyController(LoyaltyService loyaltyService) {
        this.loyaltyService = loyaltyService;
    }

    @PostMapping("/cards")
    @ResponseStatus(HttpStatus.CREATED)
    public LoyaltyCardResponse createCard(
            @Valid @RequestBody CreateLoyaltyCardRequest request) {
        return loyaltyService.createCard(request);
    }

    @PostMapping("/cards/{cardId}/visits")
    public LoyaltyCardResponse registerVisit(
            @PathVariable Long cardId,
            @Valid @RequestBody RegisterVisitRequest request) {
        return loyaltyService.registerVisit(cardId, request);
    }

    @GetMapping("/customers/{customerId}/cards")
    public List<LoyaltyCardResponse> getCustomerCards(
            @PathVariable Long customerId) {
        return loyaltyService.getCardsByCustomer(customerId);
    }
}