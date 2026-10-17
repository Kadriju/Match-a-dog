-- Match-Me database schema.
-- This file runs every time the backend starts, so every statement must be safe to repeat
-- (use IF NOT EXISTS). Naming rules are in CONTRIBUTING.md.

CREATE SCHEMA IF NOT EXISTS matching;

-- Tables are added below, in the matching schema, e.g. matching.app_user

CREATE TABLE IF NOT EXISTS matching.app_user (
    id            BIGINT GENERATED ALWAYS AS IDENTITY,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    name          VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    picture_url   VARCHAR(500),
    country       VARCHAR(50),
    city          VARCHAR(100),
    date_created  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    date_updated  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT pk_app_user PRIMARY KEY (id),
    CONSTRAINT uq_app_user_email UNIQUE (email),
    CONSTRAINT ck_app_user_role CHECK (role IN ('adopter', 'dog'))
);
