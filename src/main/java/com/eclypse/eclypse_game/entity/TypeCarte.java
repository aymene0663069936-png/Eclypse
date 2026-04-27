package com.eclypse.eclypse_game.entity;


 // CONTRAINTE  : Donne une règle que la réponse doit respecter
 // RELATION    : Crée un lien logique entre deux éléments
 // ELIMINATION : Retire une option de la liste des possibles
 // MEMOIRE     : Fait référence à une réponse d'un niveau précédent
 // BOMBE       : Piège ! −20 secondes si retournée
 
 
public enum TypeCarte {
    CONTRAINTE,
    RELATION,
    ELIMINATION,
    MEMOIRE,
    BOMBE
}