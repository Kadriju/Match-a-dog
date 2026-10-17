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
    CONSTRAINT ck_app_user_role CHECK (role IN ('adopter', 'dog')),
    CONSTRAINT ck_app_user_country CHECK (country IN ('Austria', 'Belgium', 'Bulgaria', 'Croatia', 'Cyprus', 'Czechia', 'Denmark', 'Estonia', 'Finland', 'France', 'Germany', 'Greece', 'Hungary', 'Ireland', 'Italy', 'Latvia', 'Lithuania', 'Luxembourg', 'Malta', 'Netherlands', 'Poland', 'Portugal', 'Romania', 'Slovakia', 'Slovenia', 'Spain', 'Sweden'))
);

CREATE TABLE IF NOT EXISTS matching.adopter_profile (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY,
    app_user_id         BIGINT NOT NULL,
    about_me            TEXT NOT NULL,
    living_space        VARCHAR(20) NOT NULL,
    has_yard            BOOLEAN NOT NULL,
    activity_level      VARCHAR(20) NOT NULL,
    time_alone          VARCHAR(20) NOT NULL,
    children_at_home    VARCHAR(20) NOT NULL,
    other_pets          VARCHAR(20) NOT NULL,
    experience_level    VARCHAR(20) NOT NULL,
    date_created        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    date_updated        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),

    CONSTRAINT pk_adopter_profile PRIMARY KEY (id),
    CONSTRAINT fk_adopter_profile_app_user FOREIGN KEY (app_user_id) REFERENCES matching.app_user(id),
    CONSTRAINT uq_adopter_profile_app_user UNIQUE (app_user_id),
    CONSTRAINT ck_adopter_profile_living_space CHECK (living_space IN ('apartment', 'house')),
    CONSTRAINT ck_adopter_profile_activity_level CHECK (activity_level IN ('low', 'medium', 'high')),
    CONSTRAINT ck_adopter_profile_time_alone CHECK (time_alone IN ('short', 'medium', 'long')),
    CONSTRAINT ck_adopter_profile_children_at_home CHECK (children_at_home IN ('none', 'older_only', 'young_children')),
    CONSTRAINT ck_adopter_profile_other_pets CHECK (other_pets IN ('none', 'cats', 'dogs', 'cats_and_dogs')),
    CONSTRAINT ck_adopter_profile_experience_level CHECK (experience_level IN ('first_dog', 'some', 'experienced'))
);

CREATE TABLE IF NOT EXISTS matching.adopter_preference (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY,
    app_user_id             BIGINT NOT NULL,
    wanted_size             VARCHAR(20)[] NOT NULL,
    wanted_age_group        VARCHAR(20)[] NOT NULL,
    wanted_energy_level     VARCHAR(20)[] NOT NULL,
    wanted_good_with_cats   BOOLEAN NOT NULL,
    wanted_good_with_kids   BOOLEAN NOT NULL,
    date_created            TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    date_updated            TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),

    CONSTRAINT pk_adopter_preference PRIMARY KEY (id),
    CONSTRAINT fk_adopter_preference_app_user FOREIGN KEY (app_user_id) REFERENCES matching.app_user(id),
    CONSTRAINT uq_adopter_preference_app_user UNIQUE (app_user_id),
    CONSTRAINT ck_adopter_preference_wanted_size CHECK (wanted_size <@ ARRAY['small', 'medium', 'large']::VARCHAR(20)[] AND cardinality(wanted_size) > 0),
    CONSTRAINT ck_adopter_preference_wanted_age_group CHECK (wanted_age_group <@ ARRAY['0_1', '2_5', '6_plus']::VARCHAR(20)[] AND cardinality(wanted_age_group) > 0),
    CONSTRAINT ck_adopter_preference_wanted_energy_level CHECK (wanted_energy_level <@ ARRAY['low', 'medium', 'high']::VARCHAR(20)[] AND cardinality(wanted_energy_level) > 0)
);

CREATE TABLE IF NOT EXISTS matching.adopter_country (
    id              BIGINT GENERATED ALWAYS AS IDENTITY,
    app_user_id     BIGINT NOT NULL,
    country         VARCHAR(20) NOT NULL,
    date_created    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    date_updated    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),

    CONSTRAINT pk_adopter_country PRIMARY KEY (id),
    CONSTRAINT fk_adopter_country_app_user FOREIGN KEY (app_user_id) REFERENCES matching.app_user(id),
    CONSTRAINT uq_adopter_country_app_user_country UNIQUE (country, app_user_id),
    CONSTRAINT ck_adopter_country_country CHECK (country IN ('Austria', 'Belgium', 'Bulgaria', 'Croatia', 'Cyprus', 'Czechia', 'Denmark', 'Estonia', 'Finland', 'France', 'Germany', 'Greece', 'Hungary', 'Ireland', 'Italy', 'Latvia', 'Lithuania', 'Luxembourg', 'Malta', 'Netherlands', 'Poland', 'Portugal', 'Romania', 'Slovakia', 'Slovenia', 'Spain', 'Sweden'))
);

CREATE TABLE IF NOT EXISTS matching.dog_profile (
    id              BIGINT GENERATED ALWAYS AS IDENTITY,
    app_user_id     BIGINT NOT NULL,
    platform_dog_id BIGINT,
    about_me        TEXT NOT NULL,
    size            VARCHAR(20) NOT NULL,
    age             INTEGER NOT NULL,
    sex             VARCHAR(20) NOT NULL,
    breed           VARCHAR(50) NOT NULL,
    energy_level    VARCHAR(20) NOT NULL,
    temperament     VARCHAR(20) NOT NULL,
    good_with_kids  VARCHAR(20) NOT NULL,
    good_with_cats  VARCHAR(20) NOT NULL,
    good_with_dogs  VARCHAR(20) NOT NULL,
    adoption_status VARCHAR(20) NOT NULL,
    date_created    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    date_updated    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),

    CONSTRAINT pk_dog_profile PRIMARY KEY (id),
    CONSTRAINT fk_dog_profile_app_user FOREIGN KEY (app_user_id) REFERENCES matching.app_user(id),
    CONSTRAINT uq_dog_profile_app_user UNIQUE (app_user_id),
    CONSTRAINT ck_dog_profile_size CHECK (size IN ('small', 'medium', 'large')),
    CONSTRAINT ck_dog_profile_age CHECK (age >= 0),
    CONSTRAINT ck_dog_profile_sex CHECK (sex IN ('male', 'female')),
    CONSTRAINT ck_dog_profile_energy_level CHECK (energy_level IN ('low', 'medium', 'high', 'unknown')),
    CONSTRAINT ck_dog_profile_temperament CHECK (temperament IN ('calm', 'friendly', 'shy', 'independent', 'protective', 'unknown')),
    CONSTRAINT ck_dog_profile_good_with_kids CHECK (good_with_kids IN ('yes', 'no', 'unknown')),
    CONSTRAINT ck_dog_profile_good_with_cats CHECK (good_with_cats IN ('yes', 'no', 'unknown')),
    CONSTRAINT ck_dog_profile_good_with_dogs CHECK (good_with_dogs IN ('yes', 'no', 'unknown')),
    CONSTRAINT ck_dog_profile_adoption_status CHECK (adoption_status IN ('available', 'pending', 'adopted'))
);

CREATE TABLE IF NOT EXISTS matching.dog_ideal_home (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY,
    app_user_id             BIGINT NOT NULL,
    needs_yard              VARCHAR(20) NOT NULL,
    needs_experienced_owner VARCHAR(20) NOT NULL,
    max_time_alone          VARCHAR(20) NOT NULL,
    no_small_kids           VARCHAR(20) NOT NULL,
    only_pet                VARCHAR(20) NOT NULL,
    date_created            TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    date_updated            TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),

    CONSTRAINT pk_dog_ideal_home PRIMARY KEY (id),
    CONSTRAINT fk_dog_ideal_home_app_user FOREIGN KEY (app_user_id) REFERENCES matching.app_user(id),
    CONSTRAINT uq_dog_ideal_home_app_user UNIQUE (app_user_id),
    CONSTRAINT ck_dog_ideal_home_needs_yard CHECK (needs_yard IN ('true', 'false', 'unknown')),
    CONSTRAINT ck_dog_ideal_home_needs_experienced_owner CHECK (needs_experienced_owner IN ('true', 'false', 'unknown')),
    CONSTRAINT ck_dog_ideal_home_max_time_alone CHECK (max_time_alone IN ('short', 'medium', 'long', 'unknown')),
    CONSTRAINT ck_dog_ideal_home_no_small_kids CHECK (no_small_kids IN ('yes', 'no', 'unknown')),
    CONSTRAINT ck_dog_ideal_home_only_pet CHECK (only_pet IN ('yes', 'no', 'unknown'))
);
