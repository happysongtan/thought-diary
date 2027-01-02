CREATE TABLE users (
                       id         BIGINT       NOT NULL AUTO_INCREMENT,
                       email      VARCHAR(255) NOT NULL,
                       password   VARCHAR(255) NOT NULL,
                       nickname   VARCHAR(30)  NOT NULL,
                       created_at DATETIME(6)  NOT NULL,
                       updated_at DATETIME(6)  NOT NULL,
                       PRIMARY KEY (id),
                       CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE refresh_tokens (
                                id         BIGINT      NOT NULL AUTO_INCREMENT,
                                user_id    BIGINT      NOT NULL,
                                token_hash VARCHAR(64) NOT NULL,
                                expires_at DATETIME(6) NOT NULL,
                                created_at DATETIME(6) NOT NULL,
                                updated_at DATETIME(6) NOT NULL,
                                PRIMARY KEY (id),
                                CONSTRAINT uk_refresh_tokens_token_hash UNIQUE (token_hash),
                                CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE thought_record (
                                id                  BIGINT       NOT NULL AUTO_INCREMENT,
                                user_id             BIGINT       NOT NULL,
                                recorded_at         DATETIME(6)  NOT NULL,
                                mood_before         INT          NOT NULL,
                                title               VARCHAR(100) NULL,
                                description         TEXT         NULL,
                                negative_thought    TEXT         NULL,
                                evidence            TEXT         NULL,
                                alternative_thought TEXT         NULL,
                                mood_after          INT          NULL,
                                created_at          DATETIME(6)  NOT NULL,
                                updated_at          DATETIME(6)  NOT NULL,
                                PRIMARY KEY (id),
                                CONSTRAINT fk_thought_record_user FOREIGN KEY (user_id) REFERENCES users (id),
                                INDEX idx_records_user_recorded (user_id, recorded_at)
);

CREATE TABLE record_emotions (
                                 record_id BIGINT      NOT NULL,
                                 emotion   VARCHAR(30) NOT NULL,
                                 PRIMARY KEY (record_id, emotion),
                                 CONSTRAINT fk_record_emotions_record FOREIGN KEY (record_id) REFERENCES thought_record (id)
);

CREATE TABLE record_activities (
                                   record_id BIGINT      NOT NULL,
                                   activity  VARCHAR(30) NOT NULL,
                                   PRIMARY KEY (record_id, activity),
                                   CONSTRAINT fk_record_activities_record FOREIGN KEY (record_id) REFERENCES thought_record (id)
);

CREATE TABLE record_distortions (
                                    record_id  BIGINT      NOT NULL,
                                    distortion VARCHAR(30) NOT NULL,
                                    PRIMARY KEY (record_id, distortion),
                                    CONSTRAINT fk_record_distortions_record FOREIGN KEY (record_id) REFERENCES thought_record (id)
);