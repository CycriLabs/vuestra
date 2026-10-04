-- Category hierarchy: a root category can have any number of subcategories (the parent was
-- mapped as @OneToOne, which allowed only one child per parent), and every category is
-- classified as income or expense (see CategoryClassification).

-- com.cycrilabs.vuestra.accounting.core.categories.entity.Category
ALTER TABLE categories
    DROP CONSTRAINT uk_categories_parent,
    ADD COLUMN classification VARCHAR(255) NOT NULL DEFAULT 'EXPENSE';

-- The default categories are stored with their key as name; "income" is the only income
-- category among them.
UPDATE categories
SET classification = 'INCOME'
WHERE name = 'income';

-- Subcategories have the classification of their parent.
UPDATE categories c
SET classification = p.classification
FROM categories p
WHERE c.parent_id = p.id;

ALTER TABLE categories
    ALTER COLUMN classification DROP DEFAULT;

CREATE INDEX idx_categories_parent_id
    ON categories (parent_id);
