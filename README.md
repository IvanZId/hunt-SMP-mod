# Hunt SMP PvP Mod

A Fabric mod for Minecraft Java 1.21.11.

## Tech stack
- Minecraft 1.21.11
- Fabric Loader 0.18.1
- Fabric API 0.141.7+1.21.11
- Java 21
- Fabric Loom 1.14

## Project status

The repository currently contains the build foundation, modular package layout,
validated JSON configuration, and reusable gameplay rule services. It is not
yet a playable feature-complete mod.

See:
- [Architecture](docs/ARCHITECTURE.md)
- [Implementation roadmap](docs/ROADMAP.md)

## Build
Open the project in IntelliJ IDEA using JDK 21, then run the Gradle task
`build`. The output JAR is written to `build/libs/`.

## Planned gameplay
- Sculk Sword: Blind Zone, Sound Resonance, Call of the Abyss.
- Amethyst Dagger: Corrosion, Amethyst Hail, Crystal Rift.
- Passive max health: one weapon type = +2 hearts, two = +4 hearts,
  three or more = +5 hearts.
- TNT minecart stacking up to three; only arrow-triggered explosions avoid
  block damage.
- Compact cooldown HUD, ability tooltips and unique 3D weapon models.
- Server-authoritative ability checks and anti-abuse validation.
