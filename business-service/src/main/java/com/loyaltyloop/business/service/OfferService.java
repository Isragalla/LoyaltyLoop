
package com.loyaltyloop.business.service;

import com.loyaltyloop.business.entity.Offer;
import com.loyaltyloop.business.repository.OfferRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OfferService {

    private final OfferRepository offerRepository;

    public OfferService(OfferRepository offerRepository) {
        this.offerRepository = offerRepository;
    }

    public Offer createOffer(Offer offer) {
        return offerRepository.save(offer);
    }

    public List<Offer> getAllOffers() {
        return offerRepository.findAll();
    }

    public Optional<Offer> getOfferById(Long id) {
        return offerRepository.findById(id);
    }

    public List<Offer> getOffersByBusinessId(Long businessId) {
        return offerRepository.findByBusinessId(businessId);
    }

    public List<Offer> getActiveOffersByBusinessId(Long businessId) {
        return offerRepository.findByBusinessIdAndActiveTrue(businessId);
    }

    public void deleteOffer(Long id) {
        offerRepository.deleteById(id);
    }
}
