
package com.loyaltyloop.business.controller;

import com.loyaltyloop.business.entity.Offer;
import com.loyaltyloop.business.service.OfferService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/offers")
public class OfferController {

    private final OfferService offerService;

    public OfferController(OfferService offerService) {
        this.offerService = offerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Offer createOffer(@RequestBody Offer offer) {
        return offerService.createOffer(offer);
    }

    @GetMapping
    public List<Offer> getAllOffers() {
        return offerService.getAllOffers();
    }

    @GetMapping("/{id}")
    public Optional<Offer> getOfferById(@PathVariable Long id) {
        return offerService.getOfferById(id);
    }

    @GetMapping("/business/{businessId}")
    public List<Offer> getOffersByBusinessId(
            @PathVariable Long businessId) {
        return offerService.getOffersByBusinessId(businessId);
    }

    @GetMapping("/business/{businessId}/active")
    public List<Offer> getActiveOffersByBusinessId(
            @PathVariable Long businessId) {
        return offerService.getActiveOffersByBusinessId(businessId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOffer(@PathVariable Long id) {
        offerService.deleteOffer(id);
    }
}
