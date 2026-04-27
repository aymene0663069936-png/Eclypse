package com.eclypse.eclypse_game.config;


import com.eclypse.eclypse_game.entity.*;
import com.eclypse.eclypse_game.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;



/**
 * Initialisation des données au démarrage de l'application.
 * Insère les 3 niveaux avec leurs 9 cartes si la base est vide.
 *
 * Structure de chaque niveau :
 *   Position 0-5 → 6 cartes vraies (3 paires : pairId 1, 2, 3)
 *   Position 6-8 → 3 bombes (pairId null)
 *
 * IMPORTANT : l'ordre des positions est mélangé intentionnellement
 * pour ne pas que les bombes soient toujours en bas.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private NiveauRepository niveauRepository;
    @Autowired private CarteRepository  carteRepository;

    @Override
    public void run(String... args) {
        // Ne rien faire si les données existent déjà
        if (niveauRepository.count() > 0) return;

        seederNiveau1();
        seederNiveau2();
        seederNiveau3();

        System.out.println("✅ DataInitializer : 3 niveaux créés avec succès.");
    }

    // ══════════════════════════════════════════════════════════
    //  NIVEAU 1 — QUI ?
    //  Question : Quel astronaute a disparu en premier ?
    //  Réponse  : Nova
    //  Bombes   : positions 2, 5, 7
    // ══════════════════════════════════════════════════════════
    private void seederNiveau1() {
        Niveau n = new Niveau();
        n.setNumero(1);
        n.setTitre("QUI ?");
        n.setQuestion("Quel astronaute a disparu en premier ?");
        n.setDescriptionMission(
            "Mission : Identifie l'astronaute disparu en premier dans la Station B7. " +
            "Retourne les cartes par paires pour reconstruire les preuves. " +
            "Évite les bombes — chaque explosion te coûte 20 secondes. Tu as 3 tentatives."
        );
        n.setReponseCorrecte("Nova");
        n.setTempsLimite(300);
        n.setOptionsReponse("Atlas,Nova,Vega");
        niveauRepository.save(n);

        // Paire 1 — CONTRAINTE : badge rouge → Nova (positions 0 et 1)
        creer(n, 0, "Badge Rouge",       "Le premier astronaute à disparaître portait un badge rouge distinctif ce soir-là.", TypeCarte.CONTRAINTE, 1, "📋");
        creer(n, 1, "Identification",    "Nova était le seul membre d'équipage portant un badge rouge selon le registre officiel.", TypeCarte.CONTRAINTE, 1, "📋");

        // BOMBE — position 2
        creer(n, 2, "DANGER B7",         "⚠️ Fichier de système corrompu — accès interdit niveau 4 requis", TypeCarte.BOMBE, null, "💣");

        // Paire 2 — RELATION : Atlas et Vega alibis (positions 3 et 4)
        creer(n, 3, "Témoins alibi",     "Atlas et Vega ont été vus ensemble dans le couloir Est à l'heure exacte de la disparition.", TypeCarte.RELATION, 2, "🔗");
        creer(n, 4, "Présence confirmée","Ils ont tous deux signé la feuille de présence 10 minutes après l'heure critique.", TypeCarte.RELATION, 2, "🔗");

        // BOMBE — position 5
        creer(n, 5, "Alerte Système",    "⚠️ Zone contaminée secteur B — Ne pas ouvrir sous risque d'isolation", TypeCarte.BOMBE, null, "💣");

        // Paire 3 — ELIMINATION : Atlas et Vega prouvés vivants (positions 6 et 8)
        creer(n, 6, "Registre Atlas",    "Atlas a signé le registre de sortie à 23h52, soit APRÈS l'heure critique de disparition.", TypeCarte.ELIMINATION, 3, "🚫");

        // BOMBE — position 7
        creer(n, 7, "Fichier Leurre",    "⚠️ Données falsifiées détectées — Piège système activé, ne pas analyser", TypeCarte.BOMBE, null, "💣");

        creer(n, 8, "Radio Vega",        "Vega a répondu normalement à l'appel radio de contrôle à 23h47 — il était en vie.", TypeCarte.ELIMINATION, 3, "🚫");
    }

    // ══════════════════════════════════════════════════════════
    //  NIVEAU 2 — OÙ ?
    //  Question : Dans quel secteur a eu lieu la disparition ?
    //  Réponse  : Secteur Delta
    //  Bombes   : positions 1, 4, 6
    // ══════════════════════════════════════════════════════════
    private void seederNiveau2() {
        Niveau n = new Niveau();
        n.setNumero(2);
        n.setTitre("OÙ ?");
        n.setQuestion("Dans quel secteur a eu lieu la disparition ?");
        n.setDescriptionMission(
            "Mission : Détermine le secteur exact où Nova a disparu. " +
            "Les indices sont fragmentés entre trois secteurs suspects. " +
            "Recompose la vérité par paires. 3 tentatives."
        );
        n.setReponseCorrecte("Secteur Delta");
        n.setTempsLimite(300);
        n.setOptionsReponse("Secteur Alpha,Secteur Delta,Secteur Omega");
        niveauRepository.save(n);

        // Paire 1 — CONTRAINTE : anomalie Delta (positions 0 et 2)
        creer(n, 0, "Anomalie Gravitationnelle", "Une anomalie gravitationnelle critique a été enregistrée uniquement dans le secteur Delta.", TypeCarte.CONTRAINTE, 1, "📋");

        // BOMBE — position 1
        creer(n, 1, "Classifié Niveau 5",  "⚠️ Accès restreint niveau 5 — Chiffrement militaire actif, danger d'isolation", TypeCarte.BOMBE, null, "💣");

        creer(n, 2, "Signal Perdu",        "Le signal biométrique de Nova s'est éteint exactement au-dessus du secteur Delta à 23h49.", TypeCarte.CONTRAINTE, 1, "📋");

        // Paire 2 — RELATION : Alpha et Omega exclus (positions 3 et 5)
        creer(n, 3, "Capteurs Alpha OK",   "Les capteurs du secteur Alpha étaient pleinement actifs et n'ont détecté aucun incident.", TypeCarte.RELATION, 2, "🔗");

        // BOMBE — position 4
        creer(n, 4, "Données Cryptées",   "⚠️ Chiffrement militaire — Piège d'analyse activé, contenu falsifié", TypeCarte.BOMBE, null, "💣");

        creer(n, 5, "Omega en Maintenance","Le secteur Omega était en maintenance totale depuis 48h — aucun accès physiquement possible.", TypeCarte.RELATION, 2, "🔗");

        // BOMBE — position 6
        creer(n, 6, "Leurre Système",     "⚠️ Faux rapport de détection — Désinformation intentionnelle, ne pas analyser", TypeCarte.BOMBE, null, "💣");

        // Paire 3 — ELIMINATION : caméras Alpha et portes Omega (positions 7 et 8)
        creer(n, 7, "Caméra Alpha Vide",  "La caméra 12-A du secteur Alpha montre des couloirs parfaitement vides au moment T.", TypeCarte.ELIMINATION, 3, "🚫");
        creer(n, 8, "Portes Omega Scellées","Les portes du secteur Omega étaient scellées de l'intérieur depuis 48 heures sans interruption.", TypeCarte.ELIMINATION, 3, "🚫");
    }

    // ══════════════════════════════════════════════════════════
    //  NIVEAU 3 — POURQUOI ?
    //  Question : Quelle est la cause réelle de la disparition ?
    //  Réponse  : Expérience secrète
    //  Bombes   : positions 3, 6, 8
    //  Contient une carte MEMOIRE qui référence N1 (Nova)
    // ══════════════════════════════════════════════════════════
    private void seederNiveau3() {
        Niveau n = new Niveau();
        n.setNumero(3);
        n.setTitre("POURQUOI ?");
        n.setQuestion("Quelle est la cause réelle des disparitions ?");
        n.setDescriptionMission(
            "Mission : Découvre le motif derrière toutes les disparitions. " +
            "Ta mémoire des niveaux précédents est essentielle — chaque lien compte. " +
            "La révélation (👁️) est désormais disponible. 3 tentatives."
        );
        n.setReponseCorrecte("Expérience secrète");
        n.setTempsLimite(300);
        n.setOptionsReponse("Sabotage,Expérience secrète,Erreur système");
        niveauRepository.save(n);

        // Paire 1 — CONTRAINTE + MEMOIRE : Protocole X et Nova recruté (positions 0 et 1)
        creer(n, 0, "Protocole X",         "Un protocole expérimental non-autorisé était actif dans le secteur Delta au moment précis de la disparition.", TypeCarte.CONTRAINTE, 1, "📋");
        creer(n, 1, "Dossier Nova",        "🧠 Souviens-toi : Nova (N1) portait le badge rouge réservé aux sujets du Protocole X. Il était recruté spécialement.", TypeCarte.MEMOIRE,    1, "🧠");

        // Paire 2 — RELATION : coïncidence temporelle (positions 2 et 4)
        creer(n, 2, "Coïncidence Zéro",   "La disparition de Nova et l'activation du Protocole X sont séparées de zéro secondes dans les logs.", TypeCarte.RELATION, 2, "🔗");

        // BOMBE — position 3
        creer(n, 3, "Virus Dormant",       "⚠️ Fichier infecté par virus dormant — Ouverture = isolation immédiate du terminal", TypeCarte.BOMBE, null, "💣");

        creer(n, 4, "Timing Précis",       "Les deux événements — disparition et protocole — partagent le même timestamp millisecondes.", TypeCarte.RELATION, 2, "🔗");

        // Paire 3 — ELIMINATION : pas de sabotage, systèmes OK (positions 5 et 7)
        creer(n, 5, "Pas d'Intrusion",    "Aucune trace d'intrusion externe ni d'accès non-autorisé dans les 72h précédant l'incident.", TypeCarte.ELIMINATION, 3, "🚫");

        // BOMBE — position 6
        creer(n, 6, "Fausse Piste",        "⚠️ Désinformation intentionnelle — rapport fabriqué pour couvrir le Protocole X", TypeCarte.BOMBE, null, "💣");

        creer(n, 7, "Systèmes Nominaux",  "Tous les systèmes opérationnels affichaient NOMINAL avant l'incident — aucune défaillance technique.", TypeCarte.ELIMINATION, 3, "🚫");

        // BOMBE — position 8
        creer(n, 8, "Dernier Piège",       "⚠️ Le dernier verrou de sécurité du système — accès définitivement interdit", TypeCarte.BOMBE, null, "💣");
    }

    /** Helper pour créer et sauvegarder une carte */
    private void creer(Niveau niveau, int position, String titre, String contenu,
                        TypeCarte type, Integer pairId, String icone) {
        Carte carte = new Carte();
        carte.setNiveau(niveau);
        carte.setPosition(position);
        carte.setTitreCarte(titre);
        carte.setContenu(contenu);
        carte.setTypeCarte(type);
        carte.setPairId(pairId);
        carte.setIcone(icone);
        carteRepository.save(carte);
    }
}