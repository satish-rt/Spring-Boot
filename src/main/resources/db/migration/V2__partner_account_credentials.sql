ALTER TABLE restaurant ADD COLUMN email VARCHAR(255);
ALTER TABLE restaurant ADD COLUMN password VARCHAR(255);
CREATE UNIQUE INDEX idx_restaurant_email_unique ON restaurant (email) WHERE email IS NOT NULL;

ALTER TABLE driver ADD COLUMN email VARCHAR(255);
ALTER TABLE driver ADD COLUMN password VARCHAR(255);
CREATE UNIQUE INDEX idx_driver_email_unique ON driver (email) WHERE email IS NOT NULL;
