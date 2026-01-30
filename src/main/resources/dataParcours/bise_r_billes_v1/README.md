# Scénario – Bise-R : Le Jeu des Billes Shadok

## Description
Scénario absurde et volontairement incohérent inspiré de l’univers Shadok.
Le but est de démontrer le fonctionnement du moteur indépendamment du contenu.

## Structure
- Un seul fichier `manifest.json`
- Un dossier `images/`
- Les énigmes sont définies dans le champ `puzzles`

## Types d’énigmes utilisés
- qcm
- boolean
- text

Aucun type spécifique au projet n’est utilisé.

## Progression
- Progression définie par le champ `routes`
- Utilisation de la route par défaut `"*"`
- Fins de partie :
  - `end_win` : victoire
  - `end_lose` : défaite

## Compatibilité inter-équipes
Ce scénario respecte strictement le standard fourni et peut être chargé
par toute application conforme sans modification.

## Cas d’erreurs testables
- Image manquante
- Route vers une énigme inexistante
- Type d’énigme non supporté
- Route QCM absente des choix




