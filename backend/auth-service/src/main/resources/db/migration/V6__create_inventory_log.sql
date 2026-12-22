CREATE TYPE inventory_action AS ENUM ('ADD','EDIT','DELETE');

CREATE TABLE admin_inventory_log (
  id           UUID             PRIMARY KEY DEFAULT gen_random_uuid(),
  action       inventory_action NOT NULL,
  product_id   VARCHAR(50)      NOT NULL,
  product_name VARCHAR(255),
  performed_by UUID REFERENCES users(id),
  details      JSONB,
  created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);
