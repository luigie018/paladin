CREATE TABLE pld.account_roles (
                                   account_id  UUID        NOT NULL,
                                   role_id     UUID        NOT NULL,
                                   assigned_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                   CONSTRAINT pk_account_roles
                                       PRIMARY KEY (account_id, role_id),

                                   CONSTRAINT fk_account_roles_account
                                       FOREIGN KEY (account_id)
                                           REFERENCES pld.accounts (id)
                                           ON DELETE CASCADE,

                                   CONSTRAINT fk_account_roles_role
                                       FOREIGN KEY (role_id)
                                           REFERENCES pld.roles (id)
                                           ON DELETE RESTRICT
);

CREATE INDEX idx_account_roles_role_id
    ON pld.account_roles (role_id);