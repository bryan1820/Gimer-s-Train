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

La phase 3 remplit `rails`, `trains`, `locomotives` et le rendu de la locomotive à vapeur. Les autres paquets seront remplis ensuite.

Le suivi de voie lit la forme du rail, avance le long de la courbe ou de la pente, puis passe au rail suivant par la sortie correspondante. La locomotive se conduit avec les touches avant et arrière, consomme charbon ou bois et de l'eau, et s'arrête sur la voie de freinage ou la voie de gare.

## Ressources

- `src/main/resources/assets/gimerstrains/` : ressources du jeu
- `art/blockbench/` : sources `.bbmodel`, dès la phase modèles

## Outils

Le MCP Blockbench n'était pas connecté. Les modèles sont des fichiers `.bbmodel` locaux, ouvrables dans Blockbench. La locomotive à vapeur utilise une texture 256×256, six roues et deux bielles animées. Les voies ont des textures distinctes pour la ligne droite, et la voie standard a une texture de courbe.
