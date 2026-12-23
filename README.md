# Gimer's Trains

Mod ferroviaire Minecraft **26.1.2** pour **NeoForge**.

- Mod ID : `gimerstrains`
- Nom affiché : `Gimer's Trains`
- Version actuelle : `0.1.0` (phase 1, architecture et compilation)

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

Cette version charge le mod sur un serveur dédié NeoForge 26.1.2. L'onglet créatif contient le manuel ferroviaire. Les voies, locomotives et wagons arrivent dans les phases suivantes.
