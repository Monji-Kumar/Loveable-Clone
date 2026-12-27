-- Sequences (names and increment match @SequenceGenerator)
CREATE SEQUENCE IF NOT EXISTS user_id_seq START 1 INCREMENT 1;
CREATE SEQUENCE IF NOT EXISTS o_auth_acc_seq START 1 INCREMENT 1;
CREATE SEQUENCE IF NOT EXISTS refresh_token_seq START 1 INCREMENT 1;
CREATE SEQUENCE IF NOT EXISTS project_seq START 1 INCREMENT 1;
CREATE SEQUENCE IF NOT EXISTS project_member_seq START 1 INCREMENT 1;
CREATE SEQUENCE IF NOT EXISTS project_invite_seq START 1 INCREMENT 1;
CREATE SEQUENCE IF NOT EXISTS project_file_seq START 1 INCREMENT 1;
CREATE SEQUENCE IF NOT EXISTS chat_session_seq START 1 INCREMENT 1;
CREATE SEQUENCE IF NOT EXISTS chat_msg_seq START 1 INCREMENT 1;
CREATE SEQUENCE IF NOT EXISTS chat_event_seq START 1 INCREMENT 1;

-- Users and sign-in
CREATE TABLE IF NOT EXISTS users (
                                     id                 BIGINT       PRIMARY KEY,
                                     username           VARCHAR(255) NOT NULL UNIQUE,
    name               VARCHAR(255) NOT NULL,
    email              VARCHAR(255) NOT NULL UNIQUE,
    password_hash      VARCHAR(255),
    avatar_url         VARCHAR(255),
    phone_number       VARCHAR(255) UNIQUE,
    user_role          VARCHAR(255) NOT NULL,
    is_active          BOOLEAN      NOT NULL DEFAULT TRUE,
    stripe_customer_id VARCHAR(255) UNIQUE,
    created_at         TIMESTAMPTZ  NOT NULL,
    updated_at         TIMESTAMPTZ  NOT NULL,
    deleted_at         TIMESTAMPTZ
    );

CREATE TABLE IF NOT EXISTS o_auth_account (
                                              id               BIGINT       PRIMARY KEY,
                                              user_id          BIGINT       NOT NULL REFERENCES users (id),
    auth_provider    VARCHAR(255) NOT NULL,
    provider_user_id VARCHAR(255) NOT NULL,
    email            VARCHAR(255),
    CONSTRAINT uk_oauth_provider_user UNIQUE (auth_provider, provider_user_id)
    );

CREATE TABLE IF NOT EXISTS refresh_tokens (
                                              id             BIGINT       PRIMARY KEY,
                                              user_id        BIGINT       NOT NULL REFERENCES users (id),
    token_hash     VARCHAR(255) NOT NULL UNIQUE,
    expires_at     TIMESTAMPTZ  NOT NULL,
    revoked_at     TIMESTAMPTZ,
    replaced_by_id BIGINT       UNIQUE REFERENCES refresh_tokens (id),
    created_at     TIMESTAMPTZ  NOT NULL,
    ip_address     VARCHAR(255),
    user_agent     TEXT
    );

-- Projects
CREATE TABLE IF NOT EXISTS project (
                                       id           BIGINT       PRIMARY KEY,
                                       name         VARCHAR(255) NOT NULL,
    description  VARCHAR(255),
    owner_id     BIGINT       NOT NULL REFERENCES users (id),
    template_key TEXT,
    created_at   TIMESTAMPTZ  NOT NULL,
    updated_at   TIMESTAMPTZ  NOT NULL,
    deleted_at   TIMESTAMPTZ,
    version      BIGINT
    );

CREATE TABLE IF NOT EXISTS project_members (
                                               id         BIGINT       PRIMARY KEY,
                                               project_id BIGINT       NOT NULL REFERENCES project (id),
    user_id    BIGINT       NOT NULL REFERENCES users (id),
    role       VARCHAR(255) NOT NULL,
    invited_by BIGINT       REFERENCES users (id),
    joined_at  TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_project_user UNIQUE (project_id, user_id)
    );

CREATE TABLE IF NOT EXISTS project_invite (
                                              id          BIGINT       PRIMARY KEY,
                                              project_id  BIGINT       NOT NULL REFERENCES project (id),
    email       VARCHAR(255) NOT NULL,
    role        VARCHAR(255) NOT NULL,
    invited_by  BIGINT       NOT NULL REFERENCES users (id),
    token_hash  VARCHAR(255) NOT NULL UNIQUE,
    status      VARCHAR(255) NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL,
    expires_at  TIMESTAMPTZ  NOT NULL,
    accepted_at TIMESTAMPTZ
    );

CREATE TABLE IF NOT EXISTS project_files (
                                             id           BIGINT       PRIMARY KEY,
                                             project_id   BIGINT       NOT NULL REFERENCES project (id),
    file_path    VARCHAR(255) NOT NULL,
    s3_key       VARCHAR(255) NOT NULL,
    size_bytes   BIGINT,
    content_type VARCHAR(255),
    content_hash VARCHAR(255),
    updated_by   BIGINT       NOT NULL REFERENCES users (id),
    updated_at   TIMESTAMPTZ  NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_project_path UNIQUE (project_id, file_path)
    );

-- Chat
CREATE TABLE IF NOT EXISTS chat_session (
                                            id         BIGINT       PRIMARY KEY,
                                            project_id BIGINT       NOT NULL REFERENCES project (id),
    user_id    BIGINT       NOT NULL REFERENCES users (id),
    title      VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL,
    is_active  BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at TIMESTAMPTZ
    );

CREATE TABLE IF NOT EXISTS chat_message (
                                            id              BIGINT       PRIMARY KEY,
                                            chat_session_id BIGINT       NOT NULL REFERENCES chat_session (id),
    message_role    VARCHAR(255) NOT NULL,
    content         TEXT,
    tokens_used     INTEGER      NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ  NOT NULL
    );

CREATE TABLE IF NOT EXISTS chat_event (
                                          id              BIGINT       PRIMARY KEY,
                                          chat_message_id BIGINT       NOT NULL REFERENCES chat_message (id),
    chat_event_type VARCHAR(255) NOT NULL,
    sequence_no     INTEGER      NOT NULL,
    content         TEXT,
    file_path       TEXT,
    created_at      TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_chat_event_message_seq UNIQUE (chat_message_id, sequence_no)
    );

-- Indexes
CREATE INDEX IF NOT EXISTS idx_oauth_user ON o_auth_account (user_id);
CREATE INDEX IF NOT EXISTS idx_refresh_token_user ON refresh_tokens (user_id);
CREATE INDEX IF NOT EXISTS idx_project_owner ON project (owner_id);
CREATE INDEX IF NOT EXISTS idx_project_member_user ON project_members (user_id);
CREATE INDEX IF NOT EXISTS idx_project_invite_project ON project_invite (project_id);
CREATE UNIQUE INDEX IF NOT EXISTS uk_project_invite_pending ON project_invite (project_id, email) WHERE status = 'PENDING';
CREATE INDEX IF NOT EXISTS idx_chat_session_project_user ON chat_session (project_id, user_id);
CREATE INDEX IF NOT EXISTS idx_chat_message_session ON chat_message (chat_session_id);
