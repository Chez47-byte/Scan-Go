CREATE TABLE cart_items (
  id         UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
  session_id UUID        NOT NULL REFERENCES shopping_sessions(id) ON DELETE CASCADE,
  product_id VARCHAR(50) NOT NULL REFERENCES active_products(id) ON DELETE CASCADE,
  quantity   INT         NOT NULL DEFAULT 1,
  added_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_cart_session ON cart_items(session_id);
