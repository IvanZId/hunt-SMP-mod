# Hunt SMP PvP Mod

A Fabric mod for Minecraft Java 1.21.11.

## Versioning

The mod version is maintained in `gradle.properties` as `mod_version`.
Every build produces a versioned JAR, for example:

`hunt-smp-pvp-mod-0.1.1.jar`

GitHub Actions also names the downloadable artifact with both mod and
Minecraft versions, for example:

`hunt-smp-pvp-mod-0.1.1-mc1.21.11`

Use the highest mod version when choosing between test builds. The Minecraft
version is included to avoid installing a build for the wrong game version.

## Tech stack
- Minecraft 1.21.11
- Fabric Loader 0.18.1
- Fabric API 0.141.7+1.21.11
- Java 21
- Fabric Loom 1.14

## Current implementation

- Fabric project and GitHub Actions build.
- Modular package layout and JSON configuration.
- Sculk Sword and Amethyst Dagger registered in the Combat creative tab.
- Russian and English item names and ability tooltips.
- Initial custom cuboid item models.
- Current models use vanilla block textures as a temporary art pass. Dedicated
  pixel-art textures and more detailed 3D geometry are planned as a separate
  visual polish phase.
- Server-side passive maximum-health modifier based on unique weapon types:
  - one weapon type: +2 hearts
  - two weapon types: +4 hearts
  - three or more weapon types: +5 hearts

The project is still under active development. Ability behavior and TNT
minecart mechanics have not yet been implemented.

See:
- [Architecture](docs/ARCHITECTURE.md)
- [Implementation roadmap](docs/ROADMAP.md)

## Build
Open the project in IntelliJ IDEA using JDK 21, then run the Gradle task
`build`. The output JAR is written to `build/libs/`.

## Planned gameplay
- Sculk Sword: Blind Zone, Sound Resonance, Call of the Abyss.
- Amethyst Dagger: Corrosion, Amethyst Hail, Crystal Rift.
- TNT minecart stacking up to three; only arrow-triggered explosions avoid
  block damage.
- Compact cooldown HUD, detailed activation feedback and vanilla-style effects.
- Server-authoritative ability checks and anti-abuse validation.
