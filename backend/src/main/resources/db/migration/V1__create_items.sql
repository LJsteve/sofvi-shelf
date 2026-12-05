CREATE TABLE items (
    id             BIGSERIAL PRIMARY KEY,
    name           VARCHAR(100)  NOT NULL,
    maker          VARCHAR(100),
    series         VARCHAR(100),
    color          VARCHAR(50),
    purchase_price INTEGER       CHECK (purchase_price >= 0),
    purchase_date  DATE,
    status         VARCHAR(20)   NOT NULL CHECK (status IN ('OWNED', 'RESERVED', 'WANTED')),
    memo           VARCHAR(1000),
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ   NOT NULL DEFAULT now()
);

-- 一覧の絞り込み（状態・作家）用
CREATE INDEX idx_items_status ON items (status);
CREATE INDEX idx_items_maker ON items (maker);
