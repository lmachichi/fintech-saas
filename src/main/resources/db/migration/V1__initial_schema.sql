-- ==========================================================
-- V1 : Création du schéma initial
-- ==========================================================

CREATE TABLE tenants (
                         id BINARY(16) NOT NULL,
                         name VARCHAR(150) NOT NULL,
                         created_at DATETIME(6) NOT NULL,
                         status VARCHAR(20) NOT NULL,
                         PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE users (
                       id BINARY(16) NOT NULL,
                       tenant_id BINARY(16) NULL,
                       name VARCHAR(150) NOT NULL,
                       email VARCHAR(180) NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       status VARCHAR(20) NOT NULL,
                       role VARCHAR(20) NOT NULL,
                       created_at DATETIME(6) NOT NULL,
                       PRIMARY KEY (id),
                       CONSTRAINT uk_user_email UNIQUE (email),
                       CONSTRAINT fk_users_tenant
                           FOREIGN KEY (tenant_id) REFERENCES tenants (id)
) ENGINE=InnoDB;

CREATE TABLE accounts (
                          id BINARY(16) NOT NULL,
                          tenant_id BINARY(16) NOT NULL,
                          name VARCHAR(100) NOT NULL,
                          type VARCHAR(30) NOT NULL,
                          currency VARCHAR(3) NOT NULL,
                          initial_balance DECIMAL(19,2) NOT NULL,
                          current_balance DECIMAL(19,2) NOT NULL,
                          status VARCHAR(20) NOT NULL,
                          created_at DATETIME(6) NOT NULL,
                          PRIMARY KEY (id),
                          CONSTRAINT fk_accounts_tenant
                              FOREIGN KEY (tenant_id) REFERENCES tenants (id)
) ENGINE=InnoDB;

CREATE TABLE categories (
                            id BINARY(16) NOT NULL,
                            tenant_id BINARY(16) NULL,
                            name VARCHAR(100) NOT NULL,
                            type VARCHAR(20) NOT NULL,
                            active BIT NOT NULL,
                            created_at DATETIME(6) NOT NULL,
                            PRIMARY KEY (id),
                            CONSTRAINT fk_categories_tenant
                                FOREIGN KEY (tenant_id) REFERENCES tenants (id)
) ENGINE=InnoDB;

CREATE TABLE financial_transactions (
                                        id BINARY(16) NOT NULL,
                                        tenant_id BINARY(16) NOT NULL,
                                        account_id BINARY(16) NOT NULL,
                                        category_id BINARY(16) NOT NULL,
                                        type VARCHAR(255) NOT NULL,
                                        amount DECIMAL(19,2) NOT NULL,
                                        description VARCHAR(255) NULL,
                                        transaction_date DATE NOT NULL,
                                        created_at DATETIME(6) NOT NULL,
                                        PRIMARY KEY (id),
                                        CONSTRAINT fk_transactions_tenant
                                            FOREIGN KEY (tenant_id) REFERENCES tenants (id),
                                        CONSTRAINT fk_transactions_account
                                            FOREIGN KEY (account_id) REFERENCES accounts (id),
                                        CONSTRAINT fk_transactions_category
                                            FOREIGN KEY (category_id) REFERENCES categories (id)
) ENGINE=InnoDB;

CREATE TABLE budgets (
                         id BINARY(16) NOT NULL,
                         tenant_id BINARY(16) NOT NULL,
                         account_id BINARY(16) NOT NULL,
                         category_id BINARY(16) NOT NULL,
                         budget_month DATE NOT NULL,
                         limit_amount DECIMAL(19,2) NOT NULL,
                         active BIT NOT NULL,
                         created_at DATETIME(6) NOT NULL,
                         PRIMARY KEY (id),
                         CONSTRAINT uk_budgets_tenant_account_category_month
                             UNIQUE (tenant_id, account_id, category_id, budget_month),
                         CONSTRAINT fk_budgets_tenant
                             FOREIGN KEY (tenant_id) REFERENCES tenants (id),
                         CONSTRAINT fk_budgets_account
                             FOREIGN KEY (account_id) REFERENCES accounts (id),
                         CONSTRAINT fk_budgets_category
                             FOREIGN KEY (category_id) REFERENCES categories (id)
) ENGINE=InnoDB;