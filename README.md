# Gimer's Trains

Mod ferroviaire Minecraft **26.1.2** pour **NeoForge**.

- Mod ID : `gimerstrains`
- Nom affiché : `Gimer's Trains`
- Version actuelle : `0.3.0` (phase 3, modèles et textures de la voie et de la locomotive à vapeur)

## Prérequis

- Java 25
- Gradle, via le wrapper du dépôt

## Compiler

```bash
./gradlew build
```

Le JAR est produit dans `build/libs/`.

## Lancer le client de développement

```bash
./gradlew runClient --no-configuration-cache
```

Le serveur de développement se lance avec :

```bash
./gradlew runServer --no-configuration-cache
```

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Phases](docs/PHASES.md)

Cette version ajoute la voie, la voie de gare, la voie de freinage, la voie de propulsion et la petite locomotive à vapeur, avec des modèles et textures dédiés. La locomotive se pose sur une voie, se ravitaille en charbon, bois et eau, et se conduit avec les touches avant et arrière. Les wagons, le diesel et l'électrique arrivent ensuite.
