ALTER TABLE customers
    ADD COLUMN whatsapp_opt_in BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN whatsapp_opt_in_at TIMESTAMPTZ,
    ADD CONSTRAINT customers_whatsapp_opt_in_requires_phone
        CHECK (NOT whatsapp_opt_in OR (phone IS NOT NULL AND length(trim(phone)) > 0)),
    ADD CONSTRAINT customers_whatsapp_opt_in_timestamp_consistent
        CHECK (whatsapp_opt_in = (whatsapp_opt_in_at IS NOT NULL));
