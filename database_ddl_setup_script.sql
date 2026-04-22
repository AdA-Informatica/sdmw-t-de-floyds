-- Database set-up:
USE sdmw_de_floyds_bp3;

-- Tables:
CREATE TABLE account (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL,
    username VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('USER', 'MONITOR', 'COMMUNE') NOT NULL
);

CREATE TABLE event (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL,
    description VARCHAR(255) NOT NULL,
    date DATETIME NOT NULL,
    location VARCHAR(30) NOT NULL,
    type ENUM('GASTLES', 'BELEEF_DAG', 'MDT_MISSIE', 'SOCIALE_MISSIE') NOT NULL,
    commune_id INT NOT NULL,
    event_creator_id INT NOT NULL
);

CREATE TABLE event_exercise (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL,
    description MEDIUMTEXT NOT NULL,
    time TIME NOT NULL,
    event_id INT NOT NULL
);

CREATE TABLE commune (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL,
    regio VARCHAR(30) NOT NULL
);

CREATE TABLE event_registration (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    timestamp DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    event_id INT NOT NULL,
    account_id INT NOT NULL
);

CREATE TABLE badge (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL,
    account_id INT NOT NULL,
    event_id INT NOT NULL
);

CREATE TABLE event_presence (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    present BOOLEAN NOT NULL,
    event_id INT NOT NULL,
    account_id INT NOT NULL
);

-- Foreign keys:
ALTER TABLE event
ADD CONSTRAINT fk_event_commune
FOREIGN KEY (commune_id) REFERENCES commune(id),
ADD CONSTRAINT fk_event_creator_account
FOREIGN KEY (event_creator_id) REFERENCES account(id);

ALTER TABLE event_exercise
ADD CONSTRAINT fk_event_exercise_event
FOREIGN KEY (event_id) REFERENCES event(id);

ALTER TABLE event_registration
ADD CONSTRAINT fk_event_registration_event
FOREIGN KEY (event_id) REFERENCES event(id),
ADD CONSTRAINT fk_event_registration_account
FOREIGN KEY (account_id) REFERENCES account(id);

ALTER TABLE badge
ADD CONSTRAINT fk_badge_event
FOREIGN KEY (event_id) REFERENCES event(id),
ADD CONSTRAINT fk_badge_account
FOREIGN KEY (account_id) REFERENCES account(id);

ALTER TABLE event_presence
ADD CONSTRAINT fk_event_presence_event
FOREIGN KEY (event_id) REFERENCES event(id),
ADD CONSTRAINT fk_event_presence_account
FOREIGN KEY (account_id) REFERENCES account(id);

-- Indexes:
CREATE INDEX idx_event_type ON event(type);
