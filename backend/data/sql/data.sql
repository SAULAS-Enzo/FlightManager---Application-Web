-- Données initiales des fiches publiques de l'encyclopédie Flight Manager

USE flightmanager;

INSERT INTO fiche (titre, description, logo_url, cheminpdf, date_ajout, publique, utilisateur_id)
VALUES
    ('METAR', 'Lecture et décodage des messages d''observation météorologique régulière (METAR).', NULL, '/uploads/encyclopedie-fiches/METAR.pdf', CURRENT_DATE, b'1', NULL),
    ('TAF', 'Interprétation des prévisions météorologiques d''aérodrome (Terminal Aerodrome Forecast).', NULL, '/uploads/encyclopedie-fiches/TAF.pdf', CURRENT_DATE, b'1', NULL),
    ('Altimétrie', 'Calages altimétriques QNH, QFE, QNE, altitude et niveau de transition.', NULL, '/uploads/encyclopedie-fiches/Altimétrie.pdf', CURRENT_DATE, b'1', NULL),
    ('Les pistes', 'Caractéristiques, marquages et numérotation des pistes d''aérodrome.', NULL, '/uploads/encyclopedie-fiches/Les pistes.pdf', CURRENT_DATE, b'1', NULL),
    ('Les classes d''espaces', 'Synthèse des classes d''espaces aériens OACI de A à G et services rendus.', NULL, '/uploads/encyclopedie-fiches/Les classes d_espaces.pdf', CURRENT_DATE, b'1', NULL),
    ('Les espaces aériens français', 'Organisation des espaces aériens français (CTR, TMA, FIR/UIR, zones P/R/D).', NULL, '/uploads/encyclopedie-fiches/Les espaces aériens français.pdf', CURRENT_DATE, b'1', NULL),
    ('La règle semi-circulaire', 'Choix des niveaux de croisière VFR et IFR selon la route magnétique.', NULL, '/uploads/encyclopedie-fiches/La règle semi-circulaire.pdf', CURRENT_DATE, b'1', NULL),
    ('Conditions VMC', 'Minima météorologiques de visibilité et distance aux nuages en vol à vue.', NULL, '/uploads/encyclopedie-fiches/VMC.pdf', CURRENT_DATE, b'1', NULL),
    ('Vol à Vue (VFR)', 'Principes fondamentaux et réglementation du vol à vue.', NULL, '/uploads/encyclopedie-fiches/VFR.pdf', CURRENT_DATE, b'1', NULL),
    ('Légende carte VAC', 'Guide de lecture des cartes d''approche et d''atterrissage à vue du SIA.', NULL, '/uploads/encyclopedie-fiches/Légende-carte-VAC.pdf', CURRENT_DATE, b'1', NULL);
