CREATE TABLE pld.roles (
                           id          UUID         NOT NULL,
                           code        VARCHAR(50)  NOT NULL,
                           description VARCHAR(255),
                           created_at  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           CONSTRAINT pk_roles
                               PRIMARY KEY (id),

                           CONSTRAINT uq_roles_code
                               UNIQUE (code)
);