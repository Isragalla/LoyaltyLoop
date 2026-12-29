
package com.loyaltyloop.loyalty.service;

import com.loyaltyloop.loyalty.client.CustomerClient;
import com.loyaltyloop.loyalty.client.OfferClient;
import com.loyaltyloop.loyalty.dto.CreateLoyaltyCardRequest;
import com.loyaltyloop.loyalty.dto.LoyaltyCardResponse;
import com.loyaltyloop.loyalty.dto.RegisterVisitRequest;
import com.loyaltyloop.loyalty.entity.LoyaltyCard;
import com.loyaltyloop.loyalty.entity.Reward;
import com.loyaltyloop.loyalty.event.RewardCreatedEvent;
import com.loyaltyloop.loyalty.repository.LoyaltyCardRepository;
import com.loyaltyloop.loyalty.repository.RewardRepository;
import com.loyaltyloop.loyalty.repository.VisitRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoyaltyServiceTest {

    @Mock
    private LoyaltyCardRepository cardRepository;

    @Mock
    private VisitRepository visitRepository;

    @Mock
    private RewardRepository rewardRepository;

    @Mock
    private CustomerClient customerClient;

    @Mock
    private OfferClient offerClient;

    @Mock
    private RewardEventPublisher rewardEventPublisher;

    @InjectMocks
    private LoyaltyService loyaltyService;

    private CreateLoyaltyCardRequest createRequest;

    @BeforeEach
    void setUp() {
        createRequest = new CreateLoyaltyCardRequest(5L, 1L, 1L);
    }

    private OfferClient.OfferData activeOffer(int threshold) {
        return new OfferClient.OfferData(
                1L,
                1L,
                "8 achats = 1 cafe gratuit",
                threshold,
                "Un cafe gratuit",
                true
        );
    }

    private LoyaltyCard createCard() {
        LoyaltyCard card = new LoyaltyCard();
        card.setId(2L);
        card.setCustomerId(5L);
        card.setBusinessId(1L);
        card.setOfferId(1L);
        card.setVisitsCount(3);
        card.setStatus("ACTIVE");
        card.setCreatedAt(LocalDateTime.now());
        return card;
    }

    // TEST 1 : Créer une carte avec des informations valides
    @Test
    void shouldCreateLoyaltyCardSuccessfully() {

        when(customerClient.customerExists(5L)).thenReturn(true);
        when(offerClient.getOffer(1L)).thenReturn(activeOffer(8));
        when(cardRepository.findByCustomerIdAndBusinessIdAndOfferId(5L, 1L, 1L))
                .thenReturn(Optional.empty());

        when(cardRepository.save(any(LoyaltyCard.class)))
                .thenAnswer(invocation -> {
                    LoyaltyCard card = invocation.getArgument(0);
                    card.setId(2L);
                    card.setCreatedAt(LocalDateTime.now());
                    return card;
                });

        LoyaltyCardResponse response = loyaltyService.createCard(createRequest);

        assertNotNull(response);
        assertEquals(2L, response.id());
        assertEquals(5L, response.customerId());
        assertEquals(1L, response.businessId());
        assertEquals(0, response.visitsCount());
        assertEquals("ACTIVE", response.status());

        verify(cardRepository).save(any(LoyaltyCard.class));
    }

    // TEST 2 : Refuser un client inexistant
    @Test
    void shouldRejectUnknownCustomer() {

        when(customerClient.customerExists(5L)).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> loyaltyService.createCard(createRequest)
        );

        verify(offerClient, never()).getOffer(any());
        verify(cardRepository, never()).save(any(LoyaltyCard.class));
    }

    // TEST 3 : Refuser une offre inactive
    @Test
    void shouldRejectInactiveOffer() {

        when(customerClient.customerExists(5L)).thenReturn(true);

        OfferClient.OfferData inactiveOffer =
                new OfferClient.OfferData(
                        1L, 1L, "Offre test", 8,
                        "Cafe gratuit", false
                );

        when(offerClient.getOffer(1L)).thenReturn(inactiveOffer);

        assertThrows(
                IllegalArgumentException.class,
                () -> loyaltyService.createCard(createRequest)
        );

        verify(cardRepository, never()).save(any(LoyaltyCard.class));
    }

    // TEST 4 : Refuser une offre appartenant à un autre commerce
    @Test
    void shouldRejectOfferFromAnotherBusiness() {

        when(customerClient.customerExists(5L)).thenReturn(true);

        OfferClient.OfferData anotherBusinessOffer =
                new OfferClient.OfferData(
                        1L, 99L, "Offre test", 8,
                        "Cafe gratuit", true
                );

        when(offerClient.getOffer(1L)).thenReturn(anotherBusinessOffer);

        assertThrows(
                IllegalArgumentException.class,
                () -> loyaltyService.createCard(createRequest)
        );

        verify(cardRepository, never()).save(any(LoyaltyCard.class));
    }

    // TEST 5 : Refuser une carte déjà existante
    @Test
    void shouldRejectDuplicateLoyaltyCard() {

        when(customerClient.customerExists(5L)).thenReturn(true);
        when(offerClient.getOffer(1L)).thenReturn(activeOffer(8));
        when(cardRepository.findByCustomerIdAndBusinessIdAndOfferId(5L, 1L, 1L))
                .thenReturn(Optional.of(createCard()));

        assertThrows(
                IllegalArgumentException.class,
                () -> loyaltyService.createCard(createRequest)
        );

        verify(cardRepository, never()).save(any(LoyaltyCard.class));
    }

    // TEST 6 : Enregistrer une visite sans atteindre le seuil
    @Test
    void shouldRegisterVisitSuccessfully() {

        LoyaltyCard card = createCard();

        when(cardRepository.findById(2L)).thenReturn(Optional.of(card));
        when(offerClient.getOffer(1L)).thenReturn(activeOffer(8));

        when(cardRepository.save(any(LoyaltyCard.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RegisterVisitRequest request =
                new RegisterVisitRequest("Visite de test");

        LoyaltyCardResponse response =
                loyaltyService.registerVisit(2L, request);

        assertEquals(4, response.visitsCount());
        assertEquals("ACTIVE", response.status());

        verify(visitRepository).save(any());
        verify(rewardRepository, never()).save(any(Reward.class));
        verify(rewardEventPublisher, never()).publishRewardCreated(any());
    }

    // TEST 7 : Refuser une carte inexistante
    @Test
    void shouldRejectUnknownLoyaltyCard() {

        when(cardRepository.findById(99L))
                .thenReturn(Optional.empty());

        RegisterVisitRequest request =
                new RegisterVisitRequest("Visite de test");

        assertThrows(
                IllegalArgumentException.class,
                () -> loyaltyService.registerVisit(99L, request)
        );

        verify(visitRepository, never()).save(any());
    }

    // TEST 8 : Refuser une carte déjà terminée
    @Test
    void shouldRejectCompletedCard() {

        LoyaltyCard card = createCard();
        card.setStatus("COMPLETED");

        when(cardRepository.findById(2L))
                .thenReturn(Optional.of(card));

        RegisterVisitRequest request =
                new RegisterVisitRequest("Nouvelle visite");

        assertThrows(
                IllegalArgumentException.class,
                () -> loyaltyService.registerVisit(2L, request)
        );

        verify(visitRepository, never()).save(any());
        verify(rewardEventPublisher, never()).publishRewardCreated(any());
    }

    // TEST 9 : Créer une récompense lorsque le seuil est atteint
    @Test
    void shouldCreateRewardWhenVisitThresholdIsReached() {

        LoyaltyCard card = createCard();
        card.setVisitsCount(7);

        when(cardRepository.findById(2L)).thenReturn(Optional.of(card));
        when(offerClient.getOffer(1L)).thenReturn(activeOffer(8));

        when(rewardRepository.save(any(Reward.class)))
                .thenAnswer(invocation -> {
                    Reward reward = invocation.getArgument(0);
                    reward.setId(50L);
                    return reward;
                });

        when(cardRepository.save(any(LoyaltyCard.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RegisterVisitRequest request =
                new RegisterVisitRequest("Huitieme visite");

        LoyaltyCardResponse response =
                loyaltyService.registerVisit(2L, request);

        assertEquals(8, response.visitsCount());
        assertEquals("COMPLETED", response.status());

        ArgumentCaptor<Reward> rewardCaptor =
                ArgumentCaptor.forClass(Reward.class);

        verify(rewardRepository).save(rewardCaptor.capture());

        Reward savedReward = rewardCaptor.getValue();

        assertEquals(2L, savedReward.getLoyaltyCardId());
        assertEquals(5L, savedReward.getCustomerId());
        assertEquals("Un cafe gratuit", savedReward.getDescription());
    }

    // TEST 10 : Vérifier la publication de l'événement RabbitMQ
    @Test
    void shouldPublishRewardCreatedEventWhenThresholdIsReached() {

        LoyaltyCard card = createCard();
        card.setVisitsCount(7);

        when(cardRepository.findById(2L)).thenReturn(Optional.of(card));
        when(offerClient.getOffer(1L)).thenReturn(activeOffer(8));

        when(rewardRepository.save(any(Reward.class)))
                .thenAnswer(invocation -> {
                    Reward reward = invocation.getArgument(0);
                    reward.setId(50L);
                    return reward;
                });

        when(cardRepository.save(any(LoyaltyCard.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RegisterVisitRequest request =
                new RegisterVisitRequest("Derniere visite");

        loyaltyService.registerVisit(2L, request);

        ArgumentCaptor<RewardCreatedEvent> eventCaptor =
                ArgumentCaptor.forClass(RewardCreatedEvent.class);

        verify(rewardEventPublisher).publishRewardCreated(eventCaptor.capture());

        RewardCreatedEvent event = eventCaptor.getValue();

        assertEquals(50L, event.rewardId());
        assertEquals(5L, event.customerId());
        assertEquals(1L, event.businessId());
        assertEquals(1L, event.offerId());
        assertEquals("Un cafe gratuit", event.description());
    }

    // TEST BONUS : Récupérer toutes les cartes d'un client
    @Test
    void shouldReturnCardsByCustomer() {

        LoyaltyCard card = createCard();

        when(cardRepository.findByCustomerId(5L))
                .thenReturn(List.of(card));

        List<LoyaltyCardResponse> responses =
                loyaltyService.getCardsByCustomer(5L);

        assertEquals(1, responses.size());
        assertEquals(5L, responses.get(0).customerId());
        assertEquals(2L, responses.get(0).id());

        verify(cardRepository).findByCustomerId(5L);
    }
}
