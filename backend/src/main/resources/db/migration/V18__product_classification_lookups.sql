CREATE TABLE product_varieties (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    code VARCHAR(60) NOT NULL,
    name VARCHAR(80) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_product_varieties_company_code UNIQUE(company_id, code)
);
CREATE UNIQUE INDEX uq_product_varieties_company_name ON product_varieties(company_id, lower(name));

CREATE TABLE cultivation_methods (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    code VARCHAR(60) NOT NULL,
    name VARCHAR(80) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_cultivation_methods_company_code UNIQUE(company_id, code)
);
CREATE UNIQUE INDEX uq_cultivation_methods_company_name ON cultivation_methods(company_id, lower(name));

CREATE TABLE quality_grades (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    code VARCHAR(60) NOT NULL,
    name VARCHAR(80) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_quality_grades_company_code UNIQUE(company_id, code)
);
CREATE UNIQUE INDEX uq_quality_grades_company_name ON quality_grades(company_id, lower(name));

CREATE TABLE packaging_types (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    code VARCHAR(60) NOT NULL,
    name VARCHAR(80) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_packaging_types_company_code UNIQUE(company_id, code)
);
CREATE UNIQUE INDEX uq_packaging_types_company_name ON packaging_types(company_id, lower(name));

CREATE TABLE storage_conditions (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    code VARCHAR(60) NOT NULL,
    name VARCHAR(80) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_storage_conditions_company_code UNIQUE(company_id, code)
);
CREATE UNIQUE INDEX uq_storage_conditions_company_name ON storage_conditions(company_id, lower(name));

ALTER TABLE products ADD COLUMN variety_id BIGINT REFERENCES product_varieties(id);
ALTER TABLE products ADD COLUMN cultivation_method_id BIGINT REFERENCES cultivation_methods(id);
ALTER TABLE products ADD COLUMN quality_grade_id BIGINT REFERENCES quality_grades(id);
ALTER TABLE products ADD COLUMN packaging_type_id BIGINT REFERENCES packaging_types(id);
ALTER TABLE products ADD COLUMN storage_condition_id BIGINT REFERENCES storage_conditions(id);

INSERT INTO product_varieties(company_id, code, name, sort_order)
SELECT c.id, v.code, v.name, v.sort_order
FROM companies c CROSS JOIN (VALUES
    ('APPLE_GALA', 'Mela — Gala', 1),
    ('APPLE_GOLDEN', 'Mela — Golden Delicious', 2),
    ('APPLE_FUJI', 'Mela — Fuji', 3),
    ('APPLE_GRANNY_SMITH', 'Mela — Granny Smith', 4),
    ('APPLE_PINK_LADY', 'Mela — Pink Lady', 5),
    ('APPLE_RENETTA', 'Mela — Renetta', 6),
    ('PEAR_ABATE', 'Pera — Abate', 7),
    ('PEAR_WILLIAMS', 'Pera — Williams', 8),
    ('PEAR_KAISER', 'Pera — Kaiser', 9),
    ('ORANGE_TAROCCO', 'Arancia — Tarocco', 10),
    ('ORANGE_MORO', 'Arancia — Moro', 11),
    ('ORANGE_NAVEL', 'Arancia — Navel', 12),
    ('GRAPE_ITALIA', 'Uva — Italia', 13),
    ('GRAPE_SEEDLESS', 'Uva — senza semi', 14),
    ('PEACH_YELLOW', 'Pesca — gialla', 15),
    ('PEACH_WHITE', 'Pesca — bianca', 16),
    ('NECTARINE', 'Nettarina', 17),
    ('KIWI_HAYWARD', 'Kiwi — Hayward', 18),
    ('KIWI_YELLOW', 'Kiwi — giallo', 19),
    ('TOMATO_CHERRY', 'Pomodoro — ciliegino', 20),
    ('TOMATO_DATTERINO', 'Pomodoro — datterino', 21),
    ('TOMATO_BEEFSTEAK', 'Pomodoro — cuore di bue', 22),
    ('TOMATO_SAN_MARZANO', 'Pomodoro — San Marzano', 23),
    ('POTATO_YELLOW', 'Patata — pasta gialla', 24),
    ('POTATO_RED', 'Patata — buccia rossa', 25),
    ('POTATO_NEW', 'Patata novella', 26),
    ('MELON_CANTALOUPE', 'Melone — cantalupo', 27),
    ('MELON_NETTED', 'Melone — retato', 28),
    ('OTHER', 'Altra varietà', 99)
) AS v(code, name, sort_order)
ON CONFLICT (company_id, code) DO NOTHING;

INSERT INTO cultivation_methods(company_id, code, name, sort_order)
SELECT c.id, v.code, v.name, v.sort_order
FROM companies c CROSS JOIN (VALUES
    ('CONVENTIONAL', 'Convenzionale', 1),
    ('INTEGRATED', 'Produzione integrata', 2),
    ('ORGANIC', 'Biologico', 3),
    ('BIODYNAMIC', 'Biodinamico', 4),
    ('HYDROPONIC', 'Idroponico', 5),
    ('OTHER', 'Altro', 99)
) AS v(code, name, sort_order)
ON CONFLICT (company_id, code) DO NOTHING;

INSERT INTO quality_grades(company_id, code, name, sort_order)
SELECT c.id, v.code, v.name, v.sort_order
FROM companies c CROSS JOIN (VALUES
    ('EXTRA', 'Extra', 1),
    ('CLASS_I', 'Categoria I', 2),
    ('CLASS_II', 'Categoria II', 3),
    ('CLASS_III', 'Categoria III', 4),
    ('UNCLASSIFIED', 'Non classificato', 5),
    ('OTHER', 'Altro', 99)
) AS v(code, name, sort_order)
ON CONFLICT (company_id, code) DO NOTHING;

INSERT INTO packaging_types(company_id, code, name, sort_order)
SELECT c.id, v.code, v.name, v.sort_order
FROM companies c CROSS JOIN (VALUES
    ('LOOSE', 'Sfuso', 1),
    ('CRATE', 'Cassetta', 2),
    ('CARTON', 'Cartone', 3),
    ('NET', 'Rete', 4),
    ('BAG', 'Sacchetto', 5),
    ('PUNNET', 'Vaschetta', 6),
    ('TRAY', 'Vassoio', 7),
    ('BOX', 'Scatola', 8),
    ('PACK', 'Confezione', 9),
    ('BUNCH', 'Mazzo', 10),
    ('PALLET', 'Pallet', 11),
    ('OTHER', 'Altro', 99)
) AS v(code, name, sort_order)
ON CONFLICT (company_id, code) DO NOTHING;

INSERT INTO storage_conditions(company_id, code, name, sort_order)
SELECT c.id, v.code, v.name, v.sort_order
FROM companies c CROSS JOIN (VALUES
    ('ROOM_TEMPERATURE', 'Temperatura ambiente', 1),
    ('REFRIGERATED', 'Refrigerato', 2),
    ('CONTROLLED_ATMOSPHERE', 'Atmosfera controllata', 3),
    ('FROZEN', 'Congelato', 4),
    ('DRY', 'Conservare in luogo asciutto', 5),
    ('OTHER', 'Altro', 99)
) AS v(code, name, sort_order)
ON CONFLICT (company_id, code) DO NOTHING;
