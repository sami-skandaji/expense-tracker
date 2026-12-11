CREATE TABLE expenses (
                          id              UUID           PRIMARY KEY,
                          user_id         UUID           NOT NULL,
                          category_id     UUID           NOT NULL REFERENCES categories (id),
                          amount          NUMERIC(12, 3) NOT NULL CHECK (amount > 0),
                          currency        VARCHAR(3)     NOT NULL DEFAULT 'TND',
                          expense_date    DATE           NOT NULL,
                          description     VARCHAR(255),
                          merchant        VARCHAR(100),
                          payment_method  VARCHAR(20)    NOT NULL DEFAULT 'CASH'
                              CHECK (payment_method IN ('CASH', 'CARD', 'TRANSFER', 'OTHER')),
                          created_at      TIMESTAMPTZ    NOT NULL DEFAULT now(),
                          updated_at      TIMESTAMPTZ    NOT NULL DEFAULT now(),
                          deleted_at      TIMESTAMPTZ
);

-- La requête la plus fréquente : « mes dépenses, des plus récentes aux plus anciennes »
CREATE INDEX ix_expenses_user_date
    ON expenses (user_id, expense_date DESC)
    WHERE deleted_at IS NULL;

CREATE INDEX ix_expenses_category ON expenses (category_id);