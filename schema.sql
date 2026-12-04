-- Creates the Event Management App's database and its three tables
-- Safe to run again: IF NOT EXISTS skips what is already there.

CREATE  DATABASE IF NOT EXISTS event_management;
USE event_management;

-- Everyone who can be invited. organization is NULL for an individual
-- and filled in for a representative of a company or organization.
CREATE TABLE  IF NOT EXISTS participants(
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    organization  VARCHAR(100) NULL
);

CREATE TABLE IF NOT EXISTS events (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    title        VARCHAR(100) NOT NULL,
    description  VARCHAR(255),
    start_time   DATETIME NOT NULL,
    end_time     DATETIME NOT NULL,
    location     VARCHAR(100),
    capacity     INT NOT NULL
);

-- One row per invitation. The unique pair stops the same participant
-- from being invited twice to the same event.

CREATE TABLE IF NOT EXISTS invitations (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    event_id       INT NOT NULL,
    participant_id INT NOT NULL,
    status         ENUM('PENDING', 'ACCEPTED', 'DECLINED') NOT NULL DEFAULT 'PENDING',
    UNIQUE (event_id, participant_id),
    FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    FOREIGN KEY (participant_id) REFERENCES participants (id) ON DELETE CASCADE
);