
-- ==========================================================
-- V2 : Ajouter le compte financier aux budgets
-- ==========================================================

-- 1. Ajouter un index indépendant pour la clé étrangère tenant.
-- Cela permet de supprimer ensuite l'ancien index unique.

ALTER TABLE budgets
    ADD INDEX idx_budgets_tenant_id (tenant_id);


-- 2. Supprimer l'ancien index unique.

ALTER TABLE budgets
    DROP INDEX uk_budgets_tenant_category_month;


-- 3. Créer le nouvel index unique.
-- Un budget est unique par tenant, compte, catégorie et mois.

ALTER TABLE budgets
    ADD CONSTRAINT uk_budgets_tenant_account_category_month
        UNIQUE (tenant_id, account_id, category_id, budget_month);


-- 4. Recréer la clé étrangère de catégorie.

ALTER TABLE budgets
    ADD CONSTRAINT fk_budgets_category
        FOREIGN KEY (category_id) REFERENCES categories (id);


-- 5. Ajouter la clé étrangère du compte.

ALTER TABLE budgets
    ADD CONSTRAINT fk_budgets_account
        FOREIGN KEY (account_id) REFERENCES accounts (id);
