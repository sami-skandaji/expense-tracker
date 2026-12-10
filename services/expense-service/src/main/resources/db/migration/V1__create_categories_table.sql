CREATE TABLE categories (
                            id          UUID         PRIMARY KEY,
                            user_id     UUID         NOT NULL,
    -- Vide pour une catégorie, rempli pour une sous-catégorie
                            parent_id   UUID         REFERENCES categories (id),
                            name        VARCHAR(50)  NOT NULL,
                            color       VARCHAR(7),
                            created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
                            updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
                            deleted_at  TIMESTAMPTZ
);

-- Nom unique au sein d'un même parent, pour un même utilisateur, sans tenir compte des majuscules.
-- NULLS NOT DISTINCT : deux catégories principales (parent_id vide) sont bien comparées entre elles.
CREATE UNIQUE INDEX ux_categories_user_parent_name_active
    ON categories (user_id, parent_id, lower(name)) NULLS NOT DISTINCT
    WHERE deleted_at IS NULL;

CREATE INDEX ix_categories_user ON categories (user_id);
CREATE INDEX ix_categories_parent ON categories (parent_id);