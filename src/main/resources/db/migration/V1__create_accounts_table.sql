CREATE TABLE pld.accounts (
                              id              UUID         NOT NULL,
                              email           VARCHAR(254) NOT NULL,
                              password_hash   VARCHAR(255) NOT NULL,
                              status          VARCHAR(30)  NOT NULL
                                                                    DEFAULT 'PENDING_VERIFICATION',
                              email_verified  BOOLEAN      NOT NULL DEFAULT FALSE,
                              created_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              version         BIGINT       NOT NULL DEFAULT 0,

                              CONSTRAINT pk_accounts
                                  PRIMARY KEY (id),

                              CONSTRAINT chk_accounts_status
                                  CHECK (
                                      status IN (
                                                 'PENDING_VERIFICATION',
                                                 'ACTIVE',
                                                 'SUSPENDED',
                                                 'DEACTIVATED'
                                          )
                                      )
);

CREATE UNIQUE INDEX uq_accounts_email
    ON pld.accounts (LOWER(email));