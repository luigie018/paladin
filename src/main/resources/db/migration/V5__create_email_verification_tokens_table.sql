CREATE TABLE pld.email_verification_tokens (
                                               id           UUID         NOT NULL,
                                               account_id   UUID         NOT NULL,
                                               token_hash   VARCHAR(64)  NOT NULL,
                                               created_at   TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                               expires_at   TIMESTAMPTZ  NOT NULL,
                                               consumed_at  TIMESTAMPTZ,
                                               revoked_at   TIMESTAMPTZ,
                                               version      BIGINT       NOT NULL DEFAULT 0,

                                               CONSTRAINT pk_email_verification_tokens
                                                   PRIMARY KEY (id),

                                               CONSTRAINT fk_email_verification_tokens_account
                                                   FOREIGN KEY (account_id)
                                                       REFERENCES pld.accounts (id)
                                                       ON DELETE CASCADE,

                                               CONSTRAINT uq_email_verification_tokens_hash
                                                   UNIQUE (token_hash),

                                               CONSTRAINT chk_email_verification_tokens_expiry
                                                   CHECK (expires_at > created_at),

                                               CONSTRAINT chk_email_verification_tokens_state
                                                   CHECK (consumed_at IS NULL OR revoked_at IS NULL)
);

CREATE INDEX idx_email_verification_tokens_account
    ON pld.email_verification_tokens (account_id);

CREATE UNIQUE INDEX uq_email_verification_tokens_outstanding
    ON pld.email_verification_tokens (account_id)
    WHERE consumed_at IS NULL
      AND revoked_at IS NULL;