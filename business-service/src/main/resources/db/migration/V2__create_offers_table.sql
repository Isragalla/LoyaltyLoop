
CREATE TABLE offers (
    id BIGSERIAL PRIMARY KEY,
    business_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    offer_type VARCHAR(50) NOT NULL,
    visit_threshold INTEGER NOT NULL,
    reward_description VARCHAR(255) NOT NULL,
    start_date DATE,
    end_date DATE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_offers_business
        FOREIGN KEY (business_id)
        REFERENCES businesses(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_offer_threshold
        CHECK (visit_threshold > 0)
);
