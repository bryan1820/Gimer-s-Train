# Architecture de Gimer's Trains

## Cible

| Élément | Valeur |
| --- | --- |
| Minecraft | 26.1.2 |
| Loader | NeoForge 26.1.2.130 |
| Java | 25 |
| Gradle | 9.2.1 |
| Plugin | ModDevGradle 2.0.151 |
| Mod ID | `gimerstrains` |
| Package | `com.gimer.gimerstrains` |

## Principes

Un train est une composition. La locomotive de tête avance le long d'un graphe de voie. Chaque wagon est placé à une distance d'arc fixe derrière elle. Les véhicules restent des entités pour le rendu, l'inventaire et la montée.

Les voies ont une largeur d'un bloc. Les véhicules restent centrés sur cette voie.

## Paquets

| Paquet | Rôle |
| --- | --- |
| `registration` | Blocs, items, onglets |
| `rails` | Voies, connexions, aiguillages |
| `trains` | Composition, suivi, sauvegarde |
| `locomotives` | Vapeur, diesel, électrique |
| `wagons` | Inventaires et passagers |
| `fuel` | Charbon, bois, eau, diesel |
| `energy` | Batteries, recharge, caténaire |
| `stations` | Arrêt et services |
| `signals` | Cantons et aspects |
| `menus` | Interfaces |
| `networking` | Synchronisation |
| `client` | Rendus et HUD |

Les paquets encore vides seront remplis dans les phases suivantes.

## Ressources

- `src/main/resources/assets/gimerstrains/` : ressources du jeu
- `art/blockbench/` : sources `.bbmodel`, dès la phase modèles

## Outils

Le MCP Blockbench n'était pas connecté au démarrage du projet. Les modèles seront des fichiers `.bbmodel` locaux, ouvrables dans Blockbench.
