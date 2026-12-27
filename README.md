# Hunt SMP PvP Mod

A Fabric mod for Minecraft Java 1.21.11.

## Versioning

The mod version is maintained in `gradle.properties` as `mod_version`.
Every build produces a versioned JAR, for example:

`hunt-smp-pvp-mod-0.2.0.jar`

GitHub Actions names downloadable artifacts with both mod and Minecraft
versions, for example:

`hunt-smp-pvp-mod-0.2.0-mc1.21.11`

Use the highest mod version when choosing between test builds.

## Tech stack
- Minecraft 1.21.11
- Fabric Loader 0.18.1
- Fabric API 0.141.7+1.21.11
- Java 21
- Fabric Loom 1.14

## Current implementation

- Fabric project, modular package layout and JSON configuration.
- Sculk Sword and Amethyst Dagger registered in the Combat creative tab.
- Russian and English item names and tooltips.
- Initial custom cuboid item models using vanilla block textures (temporary).
- Server-side passive maximum-health modifier based on unique weapon types:
  - one weapon type: +2 hearts
  - two weapon types: +4 hearts
  - three or more weapon types: +5 hearts
- First working ability: Sculk Sword — Blind Zone.
  - Main-hand right-click.
  - Other players in the configured radius receive Glowing and Darkness.
  - Default radius: 20 blocks; duration: 10 seconds; cooldown: 50 seconds.
  - The caster is excluded. No cooldown is consumed when there are no eligible
    players in range.
  - Activation and cooldown validation are authoritative on the server.

Other listed abilities are still under development. TNT minecart mechanics have
not yet been implemented.

See:
- [Architecture](docs/ARCHITECTURE.md)
- [Implementation roadmap](docs/ROADMAP.md)

## Build
Open the project in IntelliJ IDEA using JDK 21, then run Gradle task `build`.
The output JAR is written to `build/libs/`.

## Planned gameplay
- Sculk Sword: Sound Resonance and Call of the Abyss.
- Amethyst Dagger: Corrosion, Amethyst Hail and Crystal Rift.
- TNT minecart stacking up to three; only arrow-triggered explosions avoid
  block damage.
- Compact cooldown HUD, dedicated pixel-art textures and more detailed models.
