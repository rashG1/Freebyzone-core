CREATE TABLE listings (
                          id UUID PRIMARY KEY,
                          seller_id UUID NOT NULL,
                          type VARCHAR(20) NOT NULL,
                          title VARCHAR(255) NOT NULL,
                          description TEXT,
                          price NUMERIC(12, 2) NOT NULL,
                          status VARCHAR(20) NOT NULL,
                          created_at TIMESTAMP NOT NULL,
                          updated_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_listings_seller_id
    ON listings(seller_id);

CREATE INDEX idx_listings_status
    ON listings(status);