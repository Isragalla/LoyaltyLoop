
package com.loyaltyloop.loyalty.service;

import com.loyaltyloop.loyalty.client.CustomerClient;
import com.loyaltyloop.loyalty.client.OfferClient;
import com.loyaltyloop.loyalty.dto.CreateLoyaltyCardRequest;
import com.loyaltyloop.loyalty.dto.LoyaltyCardResponse;
import com.loyaltyloop.loyalty.dto.RegisterVisitRequest;
import com.loyaltyloop.loyalty.entity.LoyaltyCard;
import com.loyaltyloop.loyalty.entity.Reward;
import com.loyaltyloop.loyalty.entity.Visit;
import com.loyaltyloop.loyalty.event.RewardCreatedEvent;
import com.loyaltyloop.loyalty.repository.LoyaltyCardRepository;
import com.loyaltyloop.loyalty.repository.RewardRepository;
import com.loyaltyloop.loyalty.repository.VisitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LoyaltyService {

    private final LoyaltyCardRepository cardRepository;
    private final VisitRepository visitRepository;
    private final RewardRepository rewardRepository;
    private final CustomerClient customerClient;
    private final OfferClient offerClient;
    private final RewardEventPublisher rewardEventPublisher;

    public LoyaltyService(
            LoyaltyCardRepository cardRepository,
            VisitRepository visitRepository,
            RewardRepository rewardRepository,
            CustomerClient customerClient,
            OfferClient offerClient,
            RewardEventPublisher rewardEventPublisher) {
        this.cardRepository = cardRepository;
        this.visitRepository = visitRepository;
        this.rewardRepository = rewardRepository;
        this.customerClient = customerClient;
        this.offerClient = offerClient;
        this.rewardEventPublisher = rewardEventPublisher;
    }

    @Transactional
    public LoyaltyCardResponse createCard(CreateLoyaltyCardRequest request) {

        if (!customerClient.customerExists(request.customerId())) {
            throw new IllegalArgumentException("Client introuvable.");
        }

        OfferClient.OfferData offer = offerClient.getOffer(request.offerId());

        if (offer == null || !Boolean.TRUE.equals(offer.active())) {
            throw new IllegalArgumentException("Offre inexistante ou inactive.");
        }

        if (!offer.businessId().equals(request.businessId())) {
            throw new IllegalArgumentException(
                    "Cette offre n'appartient pas à ce commerce.");
        }

        if (offer.visitThreshold() == null || offer.visitThreshold() <= 0) {
            throw new IllegalArgumentException("Seuil de visites invalide.");
        }

        if (cardRepository.findByCustomerIdAndBusinessIdAndOfferId(
                request.customerId(), request.businessId(), request.offerId()
        ).isPresent()) {
            throw new IllegalArgumentException("Cette carte existe déjà.");
        }

        LoyaltyCard card = new LoyaltyCard();
        card.setCustomerId(request.customerId());
        card.setBusinessId(request.businessId());
        card.setOfferId(request.offerId());

        return toResponse(cardRepository.save(card));
    }

    @Transactional
    public LoyaltyCardResponse registerVisit(
            Long cardId, RegisterVisitRequest request) {

        LoyaltyCard card = cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Carte de fidélité introuvable."));

        if (!"ACTIVE".equals(card.getStatus())) {
            throw new IllegalArgumentException("Cette carte n'est pas active.");
        }

        OfferClient.OfferData offer = offerClient.getOffer(card.getOfferId());

        if (offer == null || !Boolean.TRUE.equals(offer.active())) {
            throw new IllegalArgumentException("Offre inactive ou introuvable.");
        }

        Visit visit = new Visit();
        visit.setLoyaltyCardId(card.getId());
        visit.setCustomerId(card.getCustomerId());
        visit.setBusinessId(card.getBusinessId());
        visit.setDescription(request.description());

        visitRepository.save(visit);

        int newCount = card.getVisitsCount() + 1;
        card.setVisitsCount(newCount);

        if (newCount >= offer.visitThreshold()) {

            Reward reward = new Reward();
            reward.setLoyaltyCardId(card.getId());
            reward.setCustomerId(card.getCustomerId());
            reward.setBusinessId(card.getBusinessId());
            reward.setOfferId(card.getOfferId());
            reward.setDescription(offer.rewardDescription());

            Reward savedReward = rewardRepository.save(reward);

            RewardCreatedEvent event = new RewardCreatedEvent(
                    savedReward.getId(),
                    savedReward.getCustomerId(),
                    savedReward.getBusinessId(),
                    savedReward.getOfferId(),
                    savedReward.getDescription()
            );

            rewardEventPublisher.publishRewardCreated(event);

            card.setStatus("COMPLETED");
        }

        return toResponse(cardRepository.save(card));
    }

    public List<LoyaltyCardResponse> getCardsByCustomer(Long customerId) {
        return cardRepository.findByCustomerId(customerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private LoyaltyCardResponse toResponse(LoyaltyCard card) {
        return new LoyaltyCardResponse(
                card.getId(),
                card.getCustomerId(),
                card.getBusinessId(),
                card.getOfferId(),
                card.getVisitsCount(),
                card.getStatus(),
                card.getCreatedAt()
        );
    }
}
