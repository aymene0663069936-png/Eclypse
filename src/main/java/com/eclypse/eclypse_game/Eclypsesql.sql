
SET FOREIGN_KEY_CHECKS = 0;
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;


-- BASE DE DONNÉES


CREATE DATABASE IF NOT EXISTS eclypse_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE eclypse_db;


-- TABLES


-- ── Table joueur 
DROP TABLE IF EXISTS partie_sauvegardee;
DROP TABLE IF EXISTS carte;
DROP TABLE IF EXISTS niveau;
DROP TABLE IF EXISTS joueur;

CREATE TABLE joueur (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    username             VARCHAR(50)  NOT NULL,
    password             VARCHAR(255) NOT NULL,
    score_total          INT          NOT NULL DEFAULT 0,
    last_level_unlocked  INT          NOT NULL DEFAULT 1,
    created_at           DATETIME,
    PRIMARY KEY (id),
    UNIQUE KEY uk_joueur_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── Table niveau 
CREATE TABLE niveau (
    id                   BIGINT        NOT NULL AUTO_INCREMENT,
    numero               INT           NOT NULL,
    titre                VARCHAR(100),
    question             VARCHAR(500),
    description_mission  TEXT,
    reponse_correcte     VARCHAR(200),
    temps_limite         INT           NOT NULL DEFAULT 120,
    options_reponse      VARCHAR(500),
    PRIMARY KEY (id),
    UNIQUE KEY uk_niveau_numero (numero)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── Table carte 
CREATE TABLE carte (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    niveau_id    BIGINT       NOT NULL,
    position     INT          NOT NULL DEFAULT 0,
    titre_carte  VARCHAR(100),
    contenu      VARCHAR(500),
    type_carte   VARCHAR(20)  NOT NULL,
    pair_id      INT,
    icone        VARCHAR(10),
    PRIMARY KEY (id),
    KEY idx_carte_niveau (niveau_id),
    CONSTRAINT fk_carte_niveau FOREIGN KEY (niveau_id)
        REFERENCES niveau (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── Table partie_sauvegardee 
CREATE TABLE partie_sauvegardee (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    joueur_id             BIGINT       NOT NULL,
    niveau_numero         INT          NOT NULL DEFAULT 1,
    status                VARCHAR(20)  NOT NULL DEFAULT 'IN_PROGRESS',
    score                 INT          NOT NULL DEFAULT 0,
    chances               INT          NOT NULL DEFAULT 3,
    temps_restant         INT          NOT NULL DEFAULT 120,
    locked_until          DATETIME,
    cartes_decouvertes    VARCHAR(200) NOT NULL DEFAULT '[]',
    aides_utilisees       VARCHAR(200) NOT NULL DEFAULT '[]',
    tentatives_mauvaises  INT          NOT NULL DEFAULT 0,
    bombes_touchees       INT          NOT NULL DEFAULT 0,
    date_sauvegarde       DATETIME,
    PRIMARY KEY (id),
    UNIQUE KEY uk_partie_joueur_niveau (joueur_id, niveau_numero),
    KEY idx_partie_joueur (joueur_id),
    CONSTRAINT fk_partie_joueur FOREIGN KEY (joueur_id)
        REFERENCES joueur (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── Index classement mondial 
CREATE INDEX idx_joueur_score ON joueur (score_total DESC);



--  3. DONNÉES — 5 NIVEAUX

--  N1 · QUI ?      · 120s · 9  cartes · 3 paires + 3 bombes
--  N2 · OÙ ?       · 150s · 12 cartes · 4 paires + 4 bombes
--  N3 · POURQUOI ? · 180s · 15 cartes · 5 paires + 5 bombes
--  N4 · COMMENT ?  · 210s · 16 cartes · 6 paires + 4 bombes
--  N5 · VÉRITÉ     · 240s · 20 cartes · 7 paires + 6 bombes




--  NIVEAU 1 — QUI ?
--  Grille 3×3 · 9 cartes · 3 paires · 120 secondes

INSERT INTO niveau
    (numero, titre, question, description_mission, reponse_correcte, temps_limite, options_reponse)
VALUES (
    1,
    'QUI ?',
    'Qui est le suspect principal dans la disparition ?',
    'Les archives de la station Alpha ont été partiellement détruites. '
    'Trois indices subsistent, formant des paires logiques. '
    'Retourne les cartes, connecte les preuves, '
    'et identifie le coupable avant que le chrono n''atteigne zéro.',
    'Agent Nova',
    120,
    'Agent Nova,Commandant Atlas,Technicien Vega,Dr Lyra'
);

INSERT INTO carte (niveau_id, position, titre_carte, contenu, type_carte, pair_id, icone) VALUES

-- Paire 1 — Badge de sécurité + Registre des accès
((SELECT id FROM niveau WHERE numero=1), 0,
 'Badge de sécurité',
 'Un badge de niveau 7 a été retrouvé sur les lieux. Seul un Agent peut en posséder un.',
 'CONTRAINTE', 1, '📋'),
((SELECT id FROM niveau WHERE numero=1), 1,
 'Registre des accès',
 'Le registre confirme : Agent Nova a utilisé un badge niveau 7 à 23h12 précisément.',
 'RELATION', 1, '🔗'),

-- Paire 2 — Empreinte + Casier biométrique
((SELECT id FROM niveau WHERE numero=1), 2,
 'Empreinte digitale',
 'Une empreinte partielle a été relevée sur le panneau de contrôle principal.',
 'RELATION', 2, '🔗'),
((SELECT id FROM niveau WHERE numero=1), 3,
 'Casier biométrique',
 'L''empreinte correspond à 94,7% au profil d''Agent Nova dans la base biométrique.',
 'CONTRAINTE', 2, '📋'),

-- Paire 3 — Alibi Atlas + Alibi Vega
((SELECT id FROM niveau WHERE numero=1), 4,
 'Alibi du Commandant',
 'Le Commandant Atlas était en réunion de crise jusqu''à minuit — 12 témoins confirment.',
 'ELIMINATION', 3, '🚫'),
((SELECT id FROM niveau WHERE numero=1), 5,
 'Alibi du Technicien',
 'Le Technicien Vega était en maintenance externe — journal de bord certifié.',
 'ELIMINATION', 3, '🚫'),

-- Bombes
((SELECT id FROM niveau WHERE numero=1), 6,
 'PIÈGE — Faux témoin',
 'Ce témoin a été récusé : son témoignage contredit les caméras de surveillance.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=1), 7,
 'PIÈGE — Document falsifié',
 'Ce rapport porte une date impossible — il a été créé APRÈS l''incident.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=1), 8,
 'PIÈGE — Fausse piste',
 'Cette carte ne correspond à aucun élément réel du dossier. C''est un leurre.',
 'BOMBE', NULL, '💣');



--  NIVEAU 2 — OÙ ?
--  Grille 4×3 · 12 cartes · 4 paires · 150 secondes

INSERT INTO niveau
    (numero, titre, question, description_mission, reponse_correcte, temps_limite, options_reponse)
VALUES (
    2,
    'OÙ ?',
    'Où a été cachée la preuve principale ?',
    'La preuve clé a disparu des archives centrales. '
    'Quatre paires d''indices pointent vers une cachette précise. '
    'Chaque erreur te coûte du temps et des points. '
    'Suis la logique, Détective.',
    'Salle des archives Delta',
    150,
    'Salle des archives Delta,Module de propulsion Gamma,Tour de contrôle Omega,Laboratoire Sigma'
);

INSERT INTO carte (niveau_id, position, titre_carte, contenu, type_carte, pair_id, icone) VALUES

-- Paire 1 — Signal thermique + Capteur Delta
((SELECT id FROM niveau WHERE numero=2), 0,
 'Signal thermique',
 'Un signal thermique anormal a été détecté dans la zone Delta lors de l''incident.',
 'RELATION', 1, '🔗'),
((SELECT id FROM niveau WHERE numero=2), 1,
 'Capteur Delta',
 'Seule la salle Delta dispose de capteurs thermiques actifs ce soir-là.',
 'CONTRAINTE', 1, '📋'),

-- Paire 2 — Traces de pas + Chaussures Nova
((SELECT id FROM niveau WHERE numero=2), 2,
 'Traces de pas',
 'Des traces de chaussures taille 42 mènent directement vers les archives Delta.',
 'RELATION', 2, '🔗'),
((SELECT id FROM niveau WHERE numero=2), 3,
 'Chaussures d''Agent Nova',
 'Agent Nova porte du 42. Autres suspects : Atlas (44), Vega (39), Lyra (37).',
 'CONTRAINTE', 2, '📋'),

-- Paire 3 — Module Gamma exclu + Tour Omega exclue
((SELECT id FROM niveau WHERE numero=2), 4,
 'Module Gamma exclu',
 'Le module Gamma était sous scellés officiels — accès physiquement impossible.',
 'ELIMINATION', 3, '🚫'),
((SELECT id FROM niveau WHERE numero=2), 5,
 'Tour Omega exclue',
 'La Tour Omega est à 8 km — aucun véhicule n''a été utilisé cette nuit-là.',
 'ELIMINATION', 3, '🚫'),

-- Paire 4 — Caméra coupée + Code de neutralisation
((SELECT id FROM niveau WHERE numero=2), 6,
 'Caméra corridor',
 'La caméra du couloir menant aux archives Delta a été neutralisée à 23h08.',
 'RELATION', 4, '🔗'),
((SELECT id FROM niveau WHERE numero=2), 7,
 'Code de neutralisation',
 'Le code de neutralisation des caméras Delta n''est connu que des Agents rang 7+.',
 'CONTRAINTE', 4, '📋'),

-- Bombes
((SELECT id FROM niveau WHERE numero=2), 8,
 'PIÈGE — Signal parasite',
 'Signal artificiel injecté pour brouiller l''analyse. Non pertinent.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=2), 9,
 'PIÈGE — Coordonnées brisées',
 'Ces coordonnées pointent hors de la station. Erreur de données corrompues.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=2), 10,
 'PIÈGE — Rapport altéré',
 'Ce document a été modifié après coup. Toutes les données sont invalides.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=2), 11,
 'PIÈGE — Horloge décalée',
 'Timestamp incorrect — décalage de 6h détecté. Source totalement non fiable.',
 'BOMBE', NULL, '💣');



--  NIVEAU 3 — POURQUOI ?
--  Grille 3×5 · 15 cartes · 5 paires · 180 secondes

INSERT INTO niveau
    (numero, titre, question, description_mission, reponse_correcte, temps_limite, options_reponse)
VALUES (
    3,
    'POURQUOI ?',
    'Quelle était la motivation du suspect ?',
    'Le mobile de l''opération reste flou. '
    'Cinq paires d''indices révèlent la véritable raison de la disparition. '
    'L''enquête se complique. Les fausses pistes se multiplient. '
    'Concentre-toi, Détective.',
    'Trahison pour les coordonnées Nexus',
    180,
    'Trahison pour les coordonnées Nexus,Vengeance personnelle,Sabotage économique,Ordre du Conseil'
);

INSERT INTO carte (niveau_id, position, titre_carte, contenu, type_carte, pair_id, icone) VALUES

-- Paire 1 — Transaction cryptée + Coordonnées Nexus
((SELECT id FROM niveau WHERE numero=3), 0,
 'Transaction cryptée',
 'Un virement de 500 000 crédits a été effectué depuis un compte anonyme vers Nova 48h avant.',
 'RELATION', 1, '🔗'),
((SELECT id FROM niveau WHERE numero=3), 1,
 'Coordonnées Nexus',
 'Les coordonnées Nexus valent des milliards sur le marché noir galactique.',
 'CONTRAINTE', 1, '📋'),

-- Paire 2 — Mémoire N1 + Données dérobées
((SELECT id FROM niveau WHERE numero=3), 2,
 'Mémoire — Dossier 01',
 'Agent Nova a accédé aux archives Delta avec son badge niveau 7 (cf. Dossier 01).',
 'MEMOIRE', 2, '🧠'),
((SELECT id FROM niveau WHERE numero=3), 3,
 'Données dérobées',
 'Les archives Delta contenaient précisément les coordonnées Nexus classifiées.',
 'RELATION', 2, '🔗'),

-- Paire 3 — Vengeance exclue + Sabotage exclu
((SELECT id FROM niveau WHERE numero=3), 4,
 'Vengeance exclue',
 'Nova n''a aucun conflit personnel connu — évaluation psychologique négative.',
 'ELIMINATION', 3, '🚫'),
((SELECT id FROM niveau WHERE numero=3), 5,
 'Sabotage exclu',
 'Aucun équipement n''a été endommagé — ce n''est pas un acte de sabotage.',
 'ELIMINATION', 3, '🚫'),

-- Paire 4 — Contact externe + Acheteur confirmé
((SELECT id FROM niveau WHERE numero=3), 6,
 'Contact externe',
 'Les relevés télécom détectent 3 appels vers une entité externe non identifiée.',
 'RELATION', 4, '🔗'),
((SELECT id FROM niveau WHERE numero=3), 7,
 'Acheteur confirmé',
 'L''entité externe est un revendeur connu de données militaires classifiées.',
 'CONTRAINTE', 4, '📋'),

-- Paire 5 — Conseil exclu + Action individuelle
((SELECT id FROM niveau WHERE numero=3), 8,
 'Ordre du Conseil exclu',
 'Le Conseil n''a émis aucun mandat cette semaine — journal officiel vérifié.',
 'ELIMINATION', 5, '🚫'),
((SELECT id FROM niveau WHERE numero=3), 9,
 'Action individuelle',
 'Aucune signature institutionnelle : Nova a agi seul, pour son propre compte.',
 'CONTRAINTE', 5, '📋'),

-- Bombes
((SELECT id FROM niveau WHERE numero=3), 10,
 'PIÈGE — Mobile fictif',
 'Ce mobile a été inventé de toutes pièces. Aucune preuve ne l''étaie.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=3), 11,
 'PIÈGE — Fausse transaction',
 'Transaction annulée — aucun transfert n''a eu lieu selon la banque centrale.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=3), 12,
 'PIÈGE — Rapport interne',
 'Ce rapport interne a été classifié puis détruit — son contenu est inconnu.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=3), 13,
 'PIÈGE — Signal brouillé',
 'Signal intercepté mais indéchiffrable. Impossible à utiliser comme preuve.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=3), 14,
 'PIÈGE — Témoin fantôme',
 'Ce témoin n''existe pas dans les registres de la station. Identité fictive.',
 'BOMBE', NULL, '💣');



--  NIVEAU 4 — COMMENT ?
--  Grille 4×4 · 16 cartes · 6 paires · 210 secondes

INSERT INTO niveau
    (numero, titre, question, description_mission, reponse_correcte, temps_limite, options_reponse)
VALUES (
    4,
    'COMMENT ?',
    'Quel mécanisme a causé la disparition massive ?',
    'Les archives du secteur Delta révèlent une technologie interdite. '
    'Six indices cryptés ont été laissés derrière. '
    'Chaque paire dévoile un fragment du protocole utilisé. '
    'Identifie le mécanisme avant que la piste ne se referme.',
    'Protocole Sigma-7',
    210,
    'Protocole Sigma-7,Virus Nexus,Champ de Torsion,Bombe Temporelle'
);

INSERT INTO carte (niveau_id, position, titre_carte, contenu, type_carte, pair_id, icone) VALUES

-- Paire 1 — Protocole scellé + Registre Delta
((SELECT id FROM niveau WHERE numero=4), 0,
 'Protocole scellé',
 'Seule une technologie de classe Δ peut affecter des milliers de personnes simultanément.',
 'CONTRAINTE', 1, '📋'),
((SELECT id FROM niveau WHERE numero=4), 1,
 'Registre Delta',
 'Le registre classe le Protocole Sigma-7 en catégorie Δ depuis 2041.',
 'RELATION', 1, '🔗'),

-- Paire 2 — Virus Nexus limité + Portée Sigma-7
((SELECT id FROM niveau WHERE numero=4), 2,
 'Capacité Virus Nexus',
 'Le Virus Nexus ne peut infecter que 500 sujets maximum par cycle d''activation.',
 'ELIMINATION', 2, '🚫'),
((SELECT id FROM niveau WHERE numero=4), 3,
 'Portée Sigma-7',
 'Protocole Sigma-7 : portée illimitée, activation possible à distance totale.',
 'CONTRAINTE', 2, '📋'),

-- Paire 3 — Trace spectrale + Mémoire N3
((SELECT id FROM niveau WHERE numero=4), 4,
 'Trace spectrale',
 'La signature spectrale sur les lieux correspond au catalyseur du Protocole Sigma-7.',
 'RELATION', 3, '🔗'),
((SELECT id FROM niveau WHERE numero=4), 5,
 'Mémoire — Dossier 03',
 'Le catalyseur spectral était la clé des archives Delta (cf. Dossier 03).',
 'MEMOIRE', 3, '🧠'),

-- Paire 4 — Déclenchement unique + Log terminal
((SELECT id FROM niveau WHERE numero=4), 6,
 'Déclenchement unique',
 'Un seul opérateur suffit à lancer Sigma-7 depuis n''importe quel terminal distant.',
 'CONTRAINTE', 4, '📋'),
((SELECT id FROM niveau WHERE numero=4), 7,
 'Log terminal',
 'Les journaux système montrent une seule connexion au terminal central cette nuit-là.',
 'RELATION', 4, '🔗'),

-- Paire 5 — Champ de Torsion limité + Zone de disparition
((SELECT id FROM niveau WHERE numero=4), 8,
 'Champ de Torsion limité',
 'Le Champ de Torsion est physiquement limité à 50 mètres de rayon d''action maximum.',
 'ELIMINATION', 5, '🚫'),
((SELECT id FROM niveau WHERE numero=4), 9,
 'Zone de disparition',
 'La disparition couvre 300 km². Le Champ de Torsion est définitivement exclu.',
 'RELATION', 5, '🔗'),

-- Paire 6 — Bombe Temporelle exclue + Distance confirmée
((SELECT id FROM niveau WHERE numero=4), 10,
 'Bombe Temporelle',
 'Une Bombe Temporelle ne fonctionne qu''en contact direct — impossible à distance.',
 'ELIMINATION', 6, '🚫'),
((SELECT id FROM niveau WHERE numero=4), 11,
 'Distance confirmée',
 'L''opérateur était à 800 km. Seul Sigma-7 opère à cette distance sans contact.',
 'CONTRAINTE', 6, '📋'),

-- Bombes
((SELECT id FROM niveau WHERE numero=4), 12,
 'PIÈGE — Faux rapport',
 'Ce document a été falsifié. Il contredit toutes les preuves physiques.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=4), 13,
 'PIÈGE — Alibi fictif',
 'Cette carte ne correspond à aucun événement réel dans les archives.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=4), 14,
 'PIÈGE — Leurre Delta',
 'Fausse piste — les coordonnées pointent vers un secteur vide et inexistant.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=4), 15,
 'PIÈGE — Horloge brisée',
 'Timestamp impossible — précède la création du protocole de 15 ans.',
 'BOMBE', NULL, '💣');



--  NIVEAU 5 — VÉRITÉ
--  Grille 4×5 · 20 cartes · 7 paires · 240 secondes

INSERT INTO niveau
    (numero, titre, question, description_mission, reponse_correcte, temps_limite, options_reponse)
VALUES (
    5,
    'VÉRITÉ',
    'Qui est le commanditaire final de la disparition d''Éclypse ?',
    'Le dossier final. Tous les indices des niveaux précédents convergent ici. '
    'Sept paires codées dissimulent l''identité du Commanditaire suprême. '
    'Chaque erreur t''éloigne de la vérité. '
    'Il n''y a pas de retour possible, Détective.',
    'Directeur Orion',
    240,
    'Directeur Orion,Agent Lyra,Conseil Nova,Fantôme Zéro'
);

INSERT INTO carte (niveau_id, position, titre_carte, contenu, type_carte, pair_id, icone) VALUES

-- Paire 1 — Mandat signé + Sceau authentifié
((SELECT id FROM niveau WHERE numero=5), 0,
 'Mandat signé',
 'Le mandat d''évacuation porte le sceau officiel du Directeur Orion — non falsifiable.',
 'CONTRAINTE', 1, '📋'),
((SELECT id FROM niveau WHERE numero=5), 1,
 'Sceau authentifié',
 'L''authentification biométrique de niveau 10 confirme : sceau d''Orion uniquement.',
 'RELATION', 1, '🔗'),

-- Paire 2 — Alibi Lyra + Présence Orion
((SELECT id FROM niveau WHERE numero=5), 2,
 'Alibi Agent Lyra',
 'Agent Lyra était en mission sur Kepler-7 lors des événements. Alibi triple vérifié.',
 'ELIMINATION', 2, '🚫'),
((SELECT id FROM niveau WHERE numero=5), 3,
 'Présence d''Orion',
 'Les caméras placent le Directeur Orion dans la tour de contrôle la nuit J.',
 'RELATION', 2, '🔗'),

-- Paire 3 — Mémoire N1 + Accréditation niveau 9
((SELECT id FROM niveau WHERE numero=5), 4,
 'Mémoire — Dossier 01',
 'Le suspect portait le badge de niveau 9 (cf. Dossier 01) — réservé aux Directeurs.',
 'MEMOIRE', 3, '🧠'),
((SELECT id FROM niveau WHERE numero=5), 5,
 'Accréditation niveau 9',
 'Seul un Directeur en exercice peut activer Sigma-7. Niveau 9 requis.',
 'CONTRAINTE', 3, '📋'),

-- Paire 4 — Conseil Nova collectif + Signature unique
((SELECT id FROM niveau WHERE numero=5), 6,
 'Conseil Nova collectif',
 'Le Conseil Nova est un organe collectif — aucun membre individuel ne peut agir seul.',
 'ELIMINATION', 4, '🚫'),
((SELECT id FROM niveau WHERE numero=5), 7,
 'Signature unique',
 'Les journaux de bord montrent une seule signature d''autorisation : celle d''Orion.',
 'RELATION', 4, '🔗'),

-- Paire 5 — Code Omega + Transmission Omega
((SELECT id FROM niveau WHERE numero=5), 8,
 'Code Omega',
 'Le code Omega d''activation de Sigma-7 est détenu exclusivement par le Directeur.',
 'CONTRAINTE', 5, '📋'),
((SELECT id FROM niveau WHERE numero=5), 9,
 'Transmission Omega',
 'Le code Omega a été transmis à 23h47 depuis le terminal personnel du Directeur Orion.',
 'RELATION', 5, '🔗'),

-- Paire 6 — Mémoire N2 + Tour propriété d'Orion
((SELECT id FROM niveau WHERE numero=5), 10,
 'Mémoire — Dossier 02',
 'La preuve clé était cachée dans la tour de contrôle du Directeur (cf. Dossier 02).',
 'MEMOIRE', 6, '🧠'),
((SELECT id FROM niveau WHERE numero=5), 11,
 'Tour propriété d''Orion',
 'La tour de contrôle est la propriété sécurisée et personnelle d''Orion depuis 2038.',
 'CONTRAINTE', 6, '📋'),

-- Paire 7 — Fantôme Zéro fictif + Analyse ADN
((SELECT id FROM niveau WHERE numero=5), 12,
 'Fantôme Zéro fictif',
 'Fantôme Zéro est une identité fictive créée par la désinformation orchestrée par Orion.',
 'ELIMINATION', 7, '🚫'),
((SELECT id FROM niveau WHERE numero=5), 13,
 'Analyse ADN',
 'L''analyse ADN démontre que Fantôme Zéro n''existe pas biologiquement. C''est un leurre.',
 'RELATION', 7, '🔗'),

-- Bombes
((SELECT id FROM niveau WHERE numero=5), 14,
 'PIÈGE — Témoin X',
 'Ce témoin a été récusé — son témoignage ne résiste pas à la contre-vérification.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=5), 15,
 'PIÈGE — Rapport falsifié',
 'Document altéré après coup. Il contredit toutes les preuves numériques.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=5), 16,
 'PIÈGE — Horloge brisée',
 'Timestamp invalide — précède la création de Sigma-7 de 15 ans.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=5), 17,
 'PIÈGE — Alias Phantom',
 'Identité fantôme introuvable dans tous les registres de la galaxie.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=5), 18,
 'PIÈGE — Coordonnées X',
 'Ces coordonnées pointent vers un secteur inexistant dans toutes les archives.',
 'BOMBE', NULL, '💣'),
((SELECT id FROM niveau WHERE numero=5), 19,
 'PIÈGE — Signal parasite',
 'Signal artificiel injecté pour brouiller l''enquête finale. Non pertinent.',
 'BOMBE', NULL, '💣');


SET FOREIGN_KEY_CHECKS = 1;



--  VÉRIFICATION FINALE

SELECT
    n.numero                                                      AS 'N°',
    n.titre                                                       AS 'Titre',
    n.temps_limite                                                AS 'Temps (s)',
    COUNT(c.id)                                                   AS 'Total cartes',
    COUNT(CASE WHEN c.pair_id IS NOT NULL THEN 1 END)             AS 'Cartes vraies',
    COUNT(CASE WHEN c.type_carte = 'BOMBE'     THEN 1 END)        AS 'Bombes',
    COUNT(DISTINCT c.pair_id)                                     AS 'Nb paires',
    n.reponse_correcte                                            AS 'Réponse correcte'
FROM niveau n
LEFT JOIN carte c ON c.niveau_id = n.id
WHERE n.numero BETWEEN 1 AND 5
GROUP BY n.id, n.numero, n.titre, n.temps_limite, n.reponse_correcte
ORDER BY n.numero;