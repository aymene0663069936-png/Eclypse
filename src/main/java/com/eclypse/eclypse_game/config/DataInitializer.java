package com.eclypse.eclypse_game.config;

import com.eclypse.eclypse_game.entity.*;
import com.eclypse.eclypse_game.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;

@Component
public class DataInitializer {

    @Autowired private NiveauRepository niveauRepository;
    @Autowired private CarteRepository  carteRepository;

    @EventListener(ContextRefreshedEvent.class)
    public void initialiserDonnees() {
        if (niveauRepository.count() > 0) return;
        seederNiveau1();
        seederNiveau2();
        seederNiveau3();
        seederNiveau4();
        seederNiveau5();
        System.out.println("✅ DataInitializer : 5 niveaux créés avec succès.");
    }

    // ══════════════════════════════════════════════════════════
    //  NIVEAU 1 — QUI ?  [FACILE]
    //  Grille 3×3 · 9 cartes · 3 paires · 120 secondes
    //  Réponse : Agent Nova
    //
    //  Difficulté : indices directs, liaisons simples
    //  Chaque paire donne un fragment clair mais incomplet seul
    // ══════════════════════════════════════════════════════════
    private void seederNiveau1() {
        Niveau n = new Niveau();
        n.setNumero(1);
        n.setTitre("QUI ?");
        n.setQuestion("Qui est le suspect principal dans la disparition ?");
        n.setDescriptionMission(
            "Les archives de la station Alpha ont été partiellement détruites. " +
            "Trois indices subsistent, formant des paires logiques. " +
            "Retourne les cartes, connecte les preuves, " +
            "et identifie le coupable avant que le chrono n'atteigne zéro."
        );
        n.setReponseCorrecte("Agent Nova");
        n.setTempsLimite(120);
        n.setOptionsReponse("Agent Nova,Commandant Atlas,Technicien Vega,Dr Lyra");
        niveauRepository.save(n);

        // Paire 1 — CONTRAINTE
        // Carte A : badge niveau 7 trouvé → appartient au corps des Agents
        // Carte B : cette nuit, un seul Agent était en poste actif dans le secteur
        // → Ensemble : le badge appartient forcément à cet Agent — mais le joueur doit encore
        //   croiser avec les autres paires pour savoir lequel exactement
        creer(n, 0, "Badge de sécurité",
            "Un badge magnétique de niveau 7 a été retrouvé près de la porte dérobée. " +
            "Ce type de badge n'est délivré qu'aux membres du corps des Agents.",
            TypeCarte.CONTRAINTE, 1, "📋");
        creer(n, 1, "Registre de service",
            "Le registre de service de cette nuit indique un seul Agent en poste actif dans le secteur. " +
            "Les autres corps — commandement et technique — étaient affectés ailleurs.",
            TypeCarte.CONTRAINTE, 1, "📋");

        // Paire 2 — RELATION
        // Carte A : empreinte relevée sur le panneau → quelqu'un a touché ce panneau
        // Carte B : comparaison biométrique → appartient à un membre du personnel actif cette nuit
        // → Ensemble : la personne qui a touché le panneau faisait partie du personnel de nuit
        //   Le joueur sait que c'est un membre interne, mais pas encore son identité précise
        creer(n, 2, "Empreinte sur le panneau",
            "Une empreinte digitale partielle a été relevée sur le panneau de contrôle principal. " +
            "Elle est suffisamment nette pour une comparaison biométrique.",
            TypeCarte.RELATION, 2, "🔗");
        creer(n, 3, "Résultat biométrique",
            "La comparaison avec la base interne donne un taux de correspondance de 94,7%. " +
            "Le profil appartient à un membre du personnel en service actif cette nuit-là.",
            TypeCarte.RELATION, 2, "🔗");

        // Paire 3 — ELIMINATION
        // Carte A : Commandant alibi vérifié par 12 témoins → exclu
        // Carte B : Technicien alibi vérifié par journal horodaté → exclu
        // → Ensemble : deux suspects éliminés. Il reste deux candidats non exclus.
        //   Le joueur doit relier avec les paires 1 et 2 pour identifier le coupable
        creer(n, 4, "Rapport de réunion",
            "Un rapport officiel place le Commandant en réunion de crise de 22h00 à 00h30. " +
            "Douze témoins ont signé le registre de présence.",
            TypeCarte.ELIMINATION, 3, "🚫");
        creer(n, 5, "Journal de maintenance",
            "Le journal technique certifié place le Technicien en intervention externe de 21h00 à 01h00. " +
            "Le véhicule de service a été géolocalisé en continu hors de la station.",
            TypeCarte.ELIMINATION, 3, "🚫");

        // Bombes
        creer(n, 6, "PIÈGE — Faux témoin",
            "Ce témoin a été récusé : son témoignage contredit les caméras de surveillance.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 7, "PIÈGE — Document falsifié",
            "Ce rapport porte une date impossible — il a été créé APRÈS l'incident.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 8, "PIÈGE — Fausse piste",
            "Cette carte ne correspond à aucun élément réel du dossier. C'est un leurre.",
            TypeCarte.BOMBE, null, "💣");
    }

    // ══════════════════════════════════════════════════════════
    //  NIVEAU 2 — OÙ ?  [FACILE-MOYEN]
    //  Grille 4×3 · 12 cartes · 4 paires · 150 secondes
    //  Réponse : Salle des archives Delta
    //
    //  Difficulté : indices géographiques et techniques
    //  Le joueur doit localiser sans qu'on nomme Delta directement
    // ══════════════════════════════════════════════════════════
    private void seederNiveau2() {
        Niveau n = new Niveau();
        n.setNumero(2);
        n.setTitre("OÙ ?");
        n.setQuestion("Où a été cachée la preuve principale ?");
        n.setDescriptionMission(
            "La preuve clé a disparu des archives centrales. " +
            "Quatre paires d'indices pointent vers une cachette précise. " +
            "Chaque erreur te coûte du temps et des points. " +
            "Suis la logique, Détective."
        );
        n.setReponseCorrecte("Salle des archives Delta");
        n.setTempsLimite(150);
        n.setOptionsReponse("Salle des archives Delta,Module de propulsion Gamma,Tour de contrôle Omega,Laboratoire Sigma");
        niveauRepository.save(n);

        // Paire 1 — RELATION
        // Carte A : anomalie thermique détectée dans le couloir est à 23h04
        // Carte B : seul un secteur du couloir est avait ses capteurs actifs cette nuit
        // → Ensemble : l'anomalie vient forcément de ce secteur actif — le joueur doit identifier lequel
        creer(n, 0, "Anomalie thermique — 23h04",
            "Les capteurs de la station ont enregistré une anomalie de chaleur localisée à 23h04. " +
            "La source est située dans le couloir est de la station.",
            TypeCarte.RELATION, 1, "🔗");
        creer(n, 1, "Capteurs actifs — nuit J",
            "Cette nuit-là, un seul secteur du couloir est disposait de capteurs thermiques actifs. " +
            "Tous les autres avaient été mis en veille pour maintenance programmée.",
            TypeCarte.RELATION, 1, "🔗");

        // Paire 2 — CONTRAINTE
        // Carte A : traces de semelles taille 42 dans le couloir est
        // Carte B : fichier anthropométrique — un seul corps du personnel correspond à cette pointure
        // → Ensemble : la règle (pointure 42) + sa vérification (un seul corps correspond)
        //   Le joueur doit relier au dossier 01 pour identifier ce corps
        creer(n, 2, "Traces de semelles",
            "Des empreintes de chaussures ont été relevées dans le couloir est, menant vers une porte sécurisée. " +
            "La pointure est estimée à 42 par l'analyse forensique.",
            TypeCarte.CONTRAINTE, 2, "📋");
        creer(n, 3, "Fichier anthropométrique",
            "Le fichier du personnel liste les pointures par corps : commandement (44, 41), technique (39, 43). " +
            "Un seul corps du personnel correspond à la pointure relevée sur les lieux.",
            TypeCarte.CONTRAINTE, 2, "📋");

        // Paire 3 — ELIMINATION
        // Carte A : secteur ouest sous scellés → inaccessible
        // Carte B : secteur nord trop loin, aucun véhicule utilisé → inaccessible
        // → Ensemble : deux lieux sont physiquement impossibles, le joueur réduit les options
        creer(n, 4, "Rapport de scellés — secteur ouest",
            "Le module du secteur ouest était sous scellés judiciaires depuis 48h avant l'incident. " +
            "Aucune entrée n'a été enregistrée dans le système de contrôle d'accès.",
            TypeCarte.ELIMINATION, 3, "🚫");
        creer(n, 5, "Rapport de distance — secteur nord",
            "Le secteur nord est situé à 8 km de la station principale. " +
            "Aucun véhicule de service n'a quitté la station cette nuit selon les logs de garage.",
            TypeCarte.ELIMINATION, 3, "🚫");

        // Paire 4 — RELATION
        // Carte A : caméra du couloir est coupée 4 minutes avant l'anomalie thermique
        // Carte B : neutralisation manuelle requiert un code réservé au personnel du couloir est
        // → Ensemble : qui a coupé la caméra avait forcément accès au couloir est cette nuit
        creer(n, 6, "Caméra — interruption à 23h08",
            "La caméra de surveillance du couloir est a été coupée à 23h08, " +
            "soit 4 minutes avant l'anomalie thermique détectée.",
            TypeCarte.RELATION, 4, "🔗");
        creer(n, 7, "Protocole de neutralisation",
            "La neutralisation manuelle d'une caméra nécessite un code d'accès de niveau supérieur. " +
            "Ce code n'est attribué qu'aux personnels affectés au couloir est cette nuit-là.",
            TypeCarte.RELATION, 4, "🔗");

        // Bombes
        creer(n, 8, "PIÈGE — Signal parasite",
            "Signal artificiel injecté pour brouiller l'analyse. Non pertinent.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 9, "PIÈGE — Coordonnées brisées",
            "Ces coordonnées pointent hors de la station. Erreur de données corrompues.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 10, "PIÈGE — Rapport altéré",
            "Ce document a été modifié après coup. Toutes les données sont invalides.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 11, "PIÈGE — Horloge décalée",
            "Timestamp incorrect — décalage de 6h détecté. Source totalement non fiable.",
            TypeCarte.BOMBE, null, "💣");
    }

    // ══════════════════════════════════════════════════════════
    //  NIVEAU 3 — POURQUOI ?  [MOYEN]
    //  Grille 3×5 · 15 cartes · 5 paires · 180 secondes
    //  Réponse : Trahison pour les coordonnées Nexus
    //
    //  Difficulté : le mobile n'est pas nommé directement
    //  Le joueur doit relier virement + données volées + acheteur
    //  sans qu'aucune paire ne dise explicitement "Nexus"
    // ══════════════════════════════════════════════════════════
    private void seederNiveau3() {
        Niveau n = new Niveau();
        n.setNumero(3);
        n.setTitre("POURQUOI ?");
        n.setQuestion("Quelle était la motivation du suspect ?");
        n.setDescriptionMission(
            "Le mobile de l'opération reste flou. " +
            "Cinq paires d'indices révèlent la véritable raison de la disparition. " +
            "L'enquête se complique. Les fausses pistes se multiplient. " +
            "Concentre-toi, Détective."
        );
        n.setReponseCorrecte("Trahison pour les coordonnées Nexus");
        n.setTempsLimite(180);
        n.setOptionsReponse("Trahison pour les coordonnées Nexus,Vengeance personnelle,Sabotage économique,Ordre du Conseil");
        niveauRepository.save(n);

        // Paire 1 — CONTRAINTE
        // Carte A : virement anonyme 48h avant → quelqu'un a été payé à l'avance
        // Carte B : compte ouvert sous identité secondaire 3 semaines avant → préparation planifiée
        // → Ensemble : l'acte était commandé et rémunéré — pas spontané. Le mobile est financier.
        //   Mais le joueur ne sait pas encore CE qui a été vendu
        creer(n, 0, "Virement anonyme",
            "Un transfert de 500 000 crédits a été effectué depuis un compte non traçable " +
            "vers un compte interne 48 heures avant l'incident.",
            TypeCarte.CONTRAINTE, 1, "📋");
        creer(n, 1, "Compte destinataire",
            "Le compte destinataire a été ouvert sous une identité secondaire trois semaines avant le virement. " +
            "Ce type de montage précède généralement une transaction illicite planifiée.",
            TypeCarte.CONTRAINTE, 1, "📋");

        // Paire 2 — MEMOIRE
        // Carte A : rappel N1 — un seul Agent avait accès au secteur cette nuit
        // Carte B : rappel N2 — la salle sécurisée contenait des données classifiées disparues
        // → Ensemble : le joueur relie "qui avait accès" à "ce qui a disparu"
        //   Il comprend qu'un Agent a volé des données — mais lesquelles ?
        creer(n, 2, "Mémoire — Dossier 01",
            "Un seul membre du personnel avait accès au couloir est cette nuit-là, " +
            "selon le registre de service (cf. Dossier 01 — QUI ?).",
            TypeCarte.MEMOIRE, 2, "🧠");
        creer(n, 3, "Mémoire — Dossier 02",
            "La salle sécurisée du couloir est contenait des données stratégiques classifiées " +
            "qui ont disparu dans les heures suivant l'incident (cf. Dossier 02 — OÙ ?).",
            TypeCarte.MEMOIRE, 2, "🧠");

        // Paire 3 — ELIMINATION
        // Carte A : aucun conflit personnel connu → vengeance exclue
        // Carte B : aucun équipement endommagé → sabotage exclu
        // → Ensemble : deux mobiles éliminés. Le joueur comprend que c'est ni émotionnel ni destructif
        creer(n, 4, "Évaluation psychologique",
            "L'évaluation annuelle du personnel ne révèle aucun conflit relationnel déclaré. " +
            "Aucun incident disciplinaire enregistré ces trois dernières années.",
            TypeCarte.ELIMINATION, 3, "🚫");
        creer(n, 5, "Rapport d'intégrité matérielle",
            "L'inspection post-incident confirme qu'aucun équipement n'a été endommagé ou détruit. " +
            "L'opération était précise et chirurgicale.",
            TypeCarte.ELIMINATION, 3, "🚫");

        // Paire 4 — RELATION
        // Carte A : 3 appels chiffrés vers une adresse externe non répertoriée avant l'incident
        // Carte B : cette adresse est connue des services pour trafic de données classifiées
        // → Ensemble : quelqu'un a contacté un acheteur de données. Le joueur comprend qu'il y a une vente
        //   mais ne connaît pas encore la nature exacte des données
        creer(n, 6, "Communications suspectes",
            "Trois appels chiffrés ont été émis depuis un terminal interne vers une adresse externe non répertoriée " +
            "dans les 72 heures précédant l'incident.",
            TypeCarte.RELATION, 4, "🔗");
        creer(n, 7, "Fichier renseignement",
            "L'adresse de destination correspond à une entité référencée par les services galactiques " +
            "pour trafic de données stratégiques militaires classifiées.",
            TypeCarte.RELATION, 4, "🔗");

        // Paire 5 — ELIMINATION
        // Carte A : aucun mandat officiel émis → pas une mission autorisée
        // Carte B : aucune signature institutionnelle dans les logs → pas un ordre collectif
        // → Ensemble : l'acte n'était ni officiel ni collectif — c'est une initiative personnelle
        creer(n, 8, "Registre des mandats",
            "Le registre officiel des mandats opérationnels ne contient aucune autorisation " +
            "émise pour cette zone dans la semaine de l'incident.",
            TypeCarte.ELIMINATION, 5, "🚫");
        creer(n, 9, "Analyse des autorisations",
            "Aucune signature institutionnelle reconnue n'apparaît dans les logs d'accès de cette nuit. " +
            "L'opération n'a pas été sanctionnée par une autorité collective.",
            TypeCarte.ELIMINATION, 5, "🚫");

        // Bombes
        creer(n, 10, "PIÈGE — Mobile fictif",
            "Ce mobile a été inventé de toutes pièces. Aucune preuve ne l'étaie.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 11, "PIÈGE — Fausse transaction",
            "Transaction annulée — aucun transfert n'a eu lieu selon la banque centrale.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 12, "PIÈGE — Rapport interne",
            "Ce rapport interne a été classifié puis détruit — son contenu est inconnu.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 13, "PIÈGE — Signal brouillé",
            "Signal intercepté mais indéchiffrable. Impossible à utiliser comme preuve.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 14, "PIÈGE — Témoin fantôme",
            "Ce témoin n'existe pas dans les registres de la station. Identité fictive.",
            TypeCarte.BOMBE, null, "💣");
    }

    // ══════════════════════════════════════════════════════════
    //  NIVEAU 4 — COMMENT ?  [DIFFICILE]
    //  Grille 4×4 · 16 cartes · 6 paires · 210 secondes
    //  Réponse : Protocole Sigma-7
    //
    //  Difficulté : indices techniques abstraits
    //  Le joueur doit éliminer 3 candidats par déduction
    //  et confirmer Sigma-7 via contrainte + mémoire + relation
    //  sans jamais que Sigma-7 soit nommé dans une paire seule
    // ══════════════════════════════════════════════════════════
    private void seederNiveau4() {
        Niveau n = new Niveau();
        n.setNumero(4);
        n.setTitre("COMMENT ?");
        n.setQuestion("Quel mécanisme a causé la disparition massive ?");
        n.setDescriptionMission(
            "Les archives du secteur Delta révèlent une technologie interdite. " +
            "Six indices cryptés ont été laissés derrière. " +
            "Chaque paire dévoile un fragment du protocole utilisé. " +
            "Identifie le mécanisme avant que la piste ne se referme."
        );
        n.setReponseCorrecte("Protocole Sigma-7");
        n.setTempsLimite(210);
        n.setOptionsReponse("Protocole Sigma-7,Virus Nexus,Champ de Torsion,Bombe Temporelle");
        niveauRepository.save(n);

        // Paire 1 — CONTRAINTE
        // Carte A : l'incident — large zone d'effet, à distance, sans dégâts physiques
        // Carte B : seules les technologies classe Δ peuvent produire cet effet
        // → Ensemble : le mécanisme est forcément classe Δ. Le joueur doit identifier lequel parmi les options
        creer(n, 0, "Rapport d'impact",
            "L'analyse de l'incident indique un effet couvrant plusieurs milliers de sujets simultanément, " +
            "à distance, sans aucun dégât physique visible sur l'infrastructure environnante.",
            TypeCarte.CONTRAINTE, 1, "📋");
        creer(n, 1, "Classification technologique",
            "Seules les technologies homologuées classe Δ peuvent produire un tel effet à distance. " +
            "Toute technologie de classe inférieure est physiquement incapable d'atteindre ce seuil.",
            TypeCarte.CONTRAINTE, 1, "📋");

        // Paire 2 — ELIMINATION
        // Carte A : Virus Nexus limité à 500 sujets par cycle
        // Carte B : l'incident a touché un volume bien supérieur à 500
        // → Ensemble : Virus Nexus exclu par capacité insuffisante
        creer(n, 2, "Fiche technique — vecteur biologique",
            "Le vecteur biologique référencé est limité à 500 sujets par cycle d'activation selon ses spécifications. " +
            "Au-delà de ce seuil, le vecteur de propagation s'effondre.",
            TypeCarte.ELIMINATION, 2, "🚫");
        creer(n, 3, "Estimation des sujets affectés",
            "L'incident a touché un volume de sujets dépassant largement la capacité maximale documentée " +
            "de tout vecteur biologique connu dans les registres de la station.",
            TypeCarte.ELIMINATION, 2, "🚫");

        // Paire 3 — MEMOIRE
        // Carte A : rappel N3 — des données d'un protocole classifié ont été volées
        // Carte B : la signature énergétique sur la scène correspond aux caractéristiques de ce protocole
        // → Ensemble : le mécanisme utilisé EST le protocole volé — le joueur fait le lien entre les dossiers
        creer(n, 4, "Mémoire — Dossier 03",
            "Les données dérobées concernaient un protocole d'activation classifié " +
            "dont les spécifications n'ont jamais été rendues publiques (cf. Dossier 03 — POURQUOI ?).",
            TypeCarte.MEMOIRE, 3, "🧠");
        creer(n, 5, "Signature énergétique résiduelle",
            "L'analyse forensique de la scène révèle une empreinte énergétique résiduelle " +
            "correspondant aux caractéristiques techniques du protocole dérobé (cf. Dossier 03).",
            TypeCarte.MEMOIRE, 3, "🧠");

        // Paire 4 — RELATION
        // Carte A : le protocole peut être déclenché par un seul opérateur à distance
        // Carte B : une seule connexion distante enregistrée cette nuit à 23h47
        // → Ensemble : un seul opérateur a déclenché quelque chose à distance cette nuit — cohérent avec le protocole
        creer(n, 6, "Conditions d'activation",
            "Les données récupérées indiquent qu'un seul opérateur suffit pour déclencher le mécanisme " +
            "depuis n'importe quel terminal distant disposant des accréditations requises.",
            TypeCarte.RELATION, 4, "🔗");
        creer(n, 7, "Log de connexion — nuit J",
            "Une unique connexion distante a été établie au terminal central à 23h47. " +
            "Aucune autre session n'était active dans la fenêtre temporelle de l'incident.",
            TypeCarte.RELATION, 4, "🔗");

        // Paire 5 — ELIMINATION
        // Carte A : Champ de Torsion limité à 50m maximum
        // Carte B : la zone d'effet couvre des centaines de km² → incompatible
        creer(n, 8, "Fiche technique — champ directionnel",
            "Le mécanisme à champ directionnel a un rayon d'action maximal certifié de 50 mètres. " +
            "Toute utilisation au-delà provoque une dissipation totale de l'effet.",
            TypeCarte.ELIMINATION, 5, "🚫");
        creer(n, 9, "Cartographie de la zone d'effet",
            "La zone touchée par l'incident s'étend sur plusieurs centaines de kilomètres carrés. " +
            "Aucun mécanisme à portée limitée ne peut expliquer cette couverture géographique.",
            TypeCarte.ELIMINATION, 5, "🚫");

        // Paire 6 — ELIMINATION
        // Carte A : dispositif de contact requiert présence physique sur zone
        // Carte B : l'opérateur était à des centaines de km lors du déclenchement
        creer(n, 10, "Fiche technique — dispositif de contact",
            "Le dispositif de contact requiert une présence physique directe sur la zone cible lors de l'activation. " +
            "Son déclenchement à distance est techniquement impossible.",
            TypeCarte.ELIMINATION, 6, "🚫");
        creer(n, 11, "Localisation de l'opérateur",
            "Les données de géolocalisation certifiées placent l'opérateur à plusieurs centaines de kilomètres " +
            "de la zone d'effet au moment précis du déclenchement.",
            TypeCarte.ELIMINATION, 6, "🚫");

        // Bombes
        creer(n, 12, "PIÈGE — Faux rapport",
            "Ce document a été falsifié. Il contredit toutes les preuves physiques.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 13, "PIÈGE — Alibi fictif",
            "Cette carte ne correspond à aucun événement réel dans les archives.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 14, "PIÈGE — Leurre Delta",
            "Fausse piste — les coordonnées pointent vers un secteur vide et inexistant.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 15, "PIÈGE — Horloge brisée",
            "Timestamp impossible — précède la création du protocole de 15 ans.",
            TypeCarte.BOMBE, null, "💣");
    }

    // ══════════════════════════════════════════════════════════
    //  NIVEAU 5 — VÉRITÉ  [TRÈS DIFFICILE]
    //  Grille 4×5 · 20 cartes · 7 paires · 240 secondes
    //  Réponse : Directeur Orion
    //
    //  Difficulté maximale : aucune paire ne cite "Orion" directement
    //  Le joueur doit croiser TOUS les dossiers précédents
    //  et déduire par élimination + convergence des indices
    // ══════════════════════════════════════════════════════════
    private void seederNiveau5() {
        Niveau n = new Niveau();
        n.setNumero(5);
        n.setTitre("VÉRITÉ");
        n.setQuestion("Qui est le commanditaire final de la disparition d'Éclypse ?");
        n.setDescriptionMission(
            "Le dossier final. Tous les indices des niveaux précédents convergent ici. " +
            "Sept paires codées dissimulent l'identité du Commanditaire suprême. " +
            "Chaque erreur t'éloigne de la vérité. " +
            "Il n'y a pas de retour possible, Détective."
        );
        n.setReponseCorrecte("Directeur Orion");
        n.setTempsLimite(240);
        n.setOptionsReponse("Directeur Orion,Agent Lyra,Conseil Nova,Fantôme Zéro");
        niveauRepository.save(n);

        // Paire 1 — CONTRAINTE
        // Carte A : mandat d'évacuation émis avec sceau niveau 10 — le plus haut
        // Carte B : un sceau niveau 10 ne peut être émis que par accréditation directionale biométrique
        // → Ensemble : le commanditaire est forcément de rang directorial — le joueur sait que c'est un Directeur
        //   mais pas encore lequel parmi les options
        creer(n, 0, "Mandat d'évacuation",
            "Un mandat d'évacuation officiel a été émis 6 heures avant l'incident. " +
            "Il porte un sceau de niveau 10 — le plus haut niveau de certification de la station.",
            TypeCarte.CONTRAINTE, 1, "📋");
        creer(n, 1, "Protocole de certification",
            "Un sceau de niveau 10 ne peut être émis que par un responsable disposant " +
            "d'une accréditation biométrique de rang directorial, non transférable et non délégable.",
            TypeCarte.CONTRAINTE, 1, "📋");

        // Paire 2 — ELIMINATION
        // Carte A : Agent Lyra absente — mission certifiée hors secteur
        // Carte B : membres du Conseil Nova tous localisés ailleurs cette nuit
        // → Ensemble : deux candidats exclus. Il reste Directeur Orion et Fantôme Zéro comme options
        creer(n, 2, "Rapport de mission externe",
            "Les archives de la flotte certifient la présence d'un Agent en mission hors secteur " +
            "durant toute la période couvrant l'incident. Trois relais de communication en attestent.",
            TypeCarte.ELIMINATION, 2, "🚫");
        creer(n, 3, "Registre de présence — organe collectif",
            "Les journaux d'accès placent tous les membres actifs d'un organe collectif supérieur " +
            "dans des secteurs distincts et éloignés durant la nuit de l'incident.",
            TypeCarte.ELIMINATION, 2, "🚫");

        // Paire 3 — MEMOIRE
        // Carte A : rappel N1 — le badge trouvé était d'un niveau supérieur au corps des Agents
        // Carte B : rappel N4 — l'activation du protocole nécessite rang directorial
        // → Ensemble : le badge + l'activation convergent vers le même rang — directorial
        //   Le joueur comprend que ce n'est pas un Agent, mais un Directeur
        creer(n, 4, "Mémoire — Dossier 01",
            "Le badge retrouvé sur les lieux était d'un niveau d'accréditation supérieur " +
            "à celui du corps des Agents (cf. Dossier 01 — QUI ?).",
            TypeCarte.MEMOIRE, 3, "🧠");
        creer(n, 5, "Mémoire — Dossier 04",
            "L'activation du protocole utilisé cette nuit nécessite une accréditation de rang directorial. " +
            "Un Agent seul ne dispose pas des droits suffisants (cf. Dossier 04 — COMMENT ?).",
            TypeCarte.MEMOIRE, 3, "🧠");

        // Paire 4 — ELIMINATION
        // Carte A : l'organe collectif ne peut agir sans vote formel — aucun vote enregistré
        // Carte B : l'identité sous nom de code n'existe dans aucune base biométrique
        // → Ensemble : Conseil Nova et Fantôme Zéro tous deux exclus — il ne reste qu'un candidat
        creer(n, 6, "Statut délibératif — organe collectif",
            "Toute décision de l'organe collectif supérieur requiert un vote formel enregistré. " +
            "Aucun vote n'a été tenu dans la semaine précédant l'incident.",
            TypeCarte.ELIMINATION, 4, "🚫");
        creer(n, 7, "Vérification biométrique — identité inconnue",
            "L'identité désignée sous le nom de code opérationnel ne correspond à aucun profil " +
            "répertorié dans les bases biométriques civiles, militaires ou administratives du secteur.",
            TypeCarte.ELIMINATION, 4, "🚫");

        // Paire 5 — RELATION
        // Carte A : le code d'activation est détenu par un unique responsable directorial en exercice
        // Carte B : ce code a été transmis depuis un terminal enregistré sous un identifiant directorial
        // → Ensemble : le responsable directorial qui détient le code l'a utilisé cette nuit
        //   Le joueur sait que c'est le Directeur en exercice — mais lequel ? Les autres paires le confirment
        creer(n, 8, "Code d'activation — accès restreint",
            "Le code nécessaire au déclenchement du protocole de la nuit J " +
            "est détenu par un unique responsable de rang directorial en exercice.",
            TypeCarte.RELATION, 5, "🔗");
        creer(n, 9, "Log de transmission — 23h47",
            "Le code d'activation a été transmis à 23h47 depuis un terminal enregistré " +
            "sous l'identifiant d'un responsable directorial de la station.",
            TypeCarte.RELATION, 5, "🔗");

        // Paire 6 — MEMOIRE
        // Carte A : rappel N2 — la salle sécurisée du couloir est était contrôlée par un rang supérieur
        // Carte B : rappel N3 — la transaction impliquait un niveau d'autorisation inaccessible aux Agents
        // → Ensemble : le joueur comprend que quelqu'un de rang directorial a orchestré l'accès ET la vente
        creer(n, 10, "Mémoire — Dossier 02",
            "L'accès à la salle sécurisée du couloir est était contrôlé par un responsable de rang supérieur " +
            "à celui du corps opérationnel (cf. Dossier 02 — OÙ ?).",
            TypeCarte.MEMOIRE, 6, "🧠");
        creer(n, 11, "Mémoire — Dossier 03",
            "La transaction avec l'entité externe impliquait un niveau d'autorisation " +
            "inaccessible au personnel opérationnel standard (cf. Dossier 03 — POURQUOI ?).",
            TypeCarte.MEMOIRE, 6, "🧠");

        // Paire 7 — ELIMINATION
        // Carte A : ADN prélevé sur scène ne correspond à aucun profil dans les 47 bases galactiques
        // Carte B : aucune existence légale dans les registres civils, militaires, administratifs
        // → Ensemble : Fantôme Zéro est une entité physiquement impossible — définitivement exclu
        creer(n, 12, "Analyse ADN — scène de l'incident",
            "L'échantillon biologique prélevé sur la scène ne correspond à aucun profil ADN " +
            "enregistré dans les 47 bases de données galactiques consultées.",
            TypeCarte.ELIMINATION, 7, "🚫");
        creer(n, 13, "Registres d'existence — résultat négatif",
            "La recherche croisée dans les registres d'état civil, militaires et administratifs " +
            "ne retourne aucune existence légale pour l'identité recherchée.",
            TypeCarte.ELIMINATION, 7, "🚫");

        // Bombes
        creer(n, 14, "PIÈGE — Témoin X",
            "Ce témoin a été récusé — son témoignage ne résiste pas à la contre-vérification.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 15, "PIÈGE — Rapport falsifié",
            "Document altéré après coup. Il contredit toutes les preuves numériques.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 16, "PIÈGE — Horloge brisée",
            "Timestamp invalide — précède la création de Sigma-7 de 15 ans.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 17, "PIÈGE — Alias Phantom",
            "Identité fantôme introuvable dans tous les registres de la galaxie.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 18, "PIÈGE — Coordonnées X",
            "Ces coordonnées pointent vers un secteur inexistant dans toutes les archives.",
            TypeCarte.BOMBE, null, "💣");
        creer(n, 19, "PIÈGE — Signal parasite",
            "Signal artificiel injecté pour brouiller l'enquête finale. Non pertinent.",
            TypeCarte.BOMBE, null, "💣");
    }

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