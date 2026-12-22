CREATE TYPE session_status AS ENUM ('ACTIVE','PAID','EXITED');
CREATE TYPE payment_method AS ENUM ('UPI','CARD','NET_BANKING','CASH');

CREATE TABLE shopping_sessions (
  id                UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
  customer_id       UUID           NOT NULL REFERENCES users(id),
  store_name        VARCHAR(120),
  status            session_status NOT NULL DEFAULT 'ACTIVE',
  subtotal          NUMERIC(10,2),
  total_discount    NUMERIC(10,2),
  tax               NUMERIC(10,2),
  grand_total       NUMERIC(10,2),
  payment_method    payment_method,
  payment_reference VARCHAR(120),
  razorpay_order_id VARCHAR(120),
  exit_qr_payload   TEXT UNIQUE,
  exit_qr_url       TEXT,
  receipt_pdf_url   TEXT,
  exit_verified_at  TIMESTAMPTZ,
  exit_verified_by  UUID REFERENCES users(id),
  paid_at           TIMESTAMPTZ,
  created_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_sessions_customer ON shopping_sessions(customer_id);
CREATE INDEX idx_sessions_status   ON shopping_sessions(status);
