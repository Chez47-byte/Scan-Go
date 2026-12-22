CREATE TABLE active_products (
  id               VARCHAR(50)   PRIMARY KEY,
  name             VARCHAR(255)  NOT NULL,
  brand            VARCHAR(120),
  category         VARCHAR(80),
  description      TEXT,
  original_price   NUMERIC(10,2) NOT NULL,
  discount_percent NUMERIC(5,2)  NOT NULL DEFAULT 0,
  final_price      NUMERIC(10,2) GENERATED ALWAYS AS
                     (ROUND(original_price*(1-discount_percent/100),2)) STORED,
  variant          JSONB,
  stock_qty        INT           NOT NULL DEFAULT 1,
  image_url        TEXT,
  created_by       UUID          REFERENCES users(id),
  created_at       TIMESTAMPTZ   NOT NULL DEFAULT now(),
  updated_at       TIMESTAMPTZ   NOT NULL DEFAULT now()
);
CREATE INDEX idx_products_category ON active_products(category);
CREATE INDEX idx_products_name ON active_products(name);
