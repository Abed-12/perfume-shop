-- Migrate perfume sizes from fixed enum strings (SIZE_50/SIZE_100) to dynamic integer milliliter values.

ALTER TABLE item_prices DROP CONSTRAINT IF EXISTS ck_item_prices_size;
ALTER TABLE order_items DROP CONSTRAINT IF EXISTS ck_order_items_size;

ALTER TABLE item_prices ADD COLUMN IF NOT EXISTS size_ml INTEGER;
ALTER TABLE order_items ADD COLUMN IF NOT EXISTS size_ml INTEGER;

UPDATE item_prices
SET size_ml = CASE perfume_size
    WHEN 'SIZE_50' THEN 50
    WHEN 'SIZE_100' THEN 100
    ELSE CAST(NULLIF(regexp_replace(perfume_size, '[^0-9]', '', 'g'), '') AS INTEGER)
END
WHERE size_ml IS NULL;

UPDATE order_items
SET size_ml = CASE perfume_size
    WHEN 'SIZE_50' THEN 50
    WHEN 'SIZE_100' THEN 100
    ELSE CAST(NULLIF(regexp_replace(perfume_size, '[^0-9]', '', 'g'), '') AS INTEGER)
END
WHERE size_ml IS NULL;

ALTER TABLE item_prices ALTER COLUMN size_ml SET NOT NULL;
ALTER TABLE order_items ALTER COLUMN size_ml SET NOT NULL;

ALTER TABLE item_prices ADD CONSTRAINT ck_item_prices_size_ml CHECK (size_ml > 0 AND size_ml <= 1000);
ALTER TABLE order_items ADD CONSTRAINT ck_order_items_size_ml CHECK (size_ml > 0 AND size_ml <= 1000);

DROP INDEX IF EXISTS idx_item_prices_item_active_size;
CREATE INDEX IF NOT EXISTS idx_item_prices_item_active_size_ml ON item_prices (item_id, is_active, size_ml);

ALTER TABLE item_prices DROP COLUMN IF EXISTS perfume_size;
ALTER TABLE order_items DROP COLUMN IF EXISTS perfume_size;
