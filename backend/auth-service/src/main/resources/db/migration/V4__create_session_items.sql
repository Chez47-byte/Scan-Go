CREATE TABLE session_items (
  id               UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
  session_id       UUID         NOT NULL REFERENCES shopping_sessions(id) ON DELETE CASCADE,
  product_id       VARCHAR(50),
  product_name     VARCHAR(255) NOT NULL,
  brand            VARCHAR(120),
  variant          JSONB,
  original_price   NUMERIC(10,2) NOT NULL,
  discount_percent NUMERIC(5,2),
  final_price      NUMERIC(10,2) NOT NULL,
  quantity         INT          NOT NULL DEFAULT 1,
  line_total       NUMERIC(10,2) NOT NULL
);
CREATE INDEX idx_session_items_session ON session_items(session_id);
