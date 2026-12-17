-- Schéma relationnel MariaDB pour Flight Manager

CREATE DATABASE IF NOT EXISTS flightmanager
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE flightmanager;

CREATE TABLE IF NOT EXISTS utilisateur (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nom_utilisateur VARCHAR(255) NOT NULL,
    adresse_mail VARCHAR(255) NOT NULL,
    mot_de_passe VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_utilisateur_nom (nom_utilisateur),
    UNIQUE KEY uk_utilisateur_mail (adresse_mail)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS utilisateur_seq (
    next_not_cached_value BIGINT(21) NOT NULL,
    minimum_value BIGINT(21) NOT NULL,
    maximum_value BIGINT(21) NOT NULL,
    start_value BIGINT(21) NOT NULL COMMENT 'start value when sequences is created or value if RESTART is used',
    increment BIGINT(21) NOT NULL COMMENT 'increment value',
    cache_size BIGINT(21) UNSIGNED NOT NULL,
    cycle_option TINYINT(1) UNSIGNED NOT NULL COMMENT '0 if no cycles are allowed, 1 if the sequence should begin a new cycle when maximum_value is passed',
    cycle_count BIGINT(21) NOT NULL COMMENT 'How many cycles have been done'
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS fiche (
    id_fiche BIGINT NOT NULL AUTO_INCREMENT,
    titre VARCHAR(255) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    logo_url VARCHAR(255) DEFAULT NULL,
    cheminpdf VARCHAR(255) NOT NULL,
    date_ajout DATE NOT NULL,
    publique BIT(1) NOT NULL DEFAULT b'0',
    utilisateur_id BIGINT DEFAULT NULL,
    PRIMARY KEY (id_fiche),
    KEY fk_fiche_utilisateur (utilisateur_id),
    CONSTRAINT fk_fiche_utilisateur FOREIGN KEY (utilisateur_id)
        REFERENCES utilisateur (id)
        ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
