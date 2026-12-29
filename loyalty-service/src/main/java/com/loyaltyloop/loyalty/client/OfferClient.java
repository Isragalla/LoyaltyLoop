package com.loyaltyloop.loyalty.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class OfferClient {

    private final RestClient restClient;

    public OfferClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://localhost:8081")
                .build();
    }

    public OfferData getOffer(Long offerId) {
        try {
            return restClient.get()
                    .uri("/api/offers/{id}", offerId)
                    .retrieve()
                    .body(OfferData.class);

        } catch (RestClientException exception) {
            throw new RuntimeException(
                    "Impossible de récupérer l'offre " + offerId,
                    exception
            );
        }
    }

    public record OfferData(
            Long id,
            Long businessId,
            String title,
            Integer visitThreshold,
            String rewardDescription,
            Boolean active
    ) {}
}