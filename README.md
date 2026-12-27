# Hunt SMP PvP Mod

A Fabric mod for Minecraft Java 1.21.11.

## Versioning

The mod version is maintained in `gradle.properties` as `mod_version`.
Every build produces a versioned JAR, for example:

`hunt-smp-pvp-mod-0.3.0.jar`

GitHub Actions names downloadable artifacts with both mod and Minecraft
versions, for example:

`hunt-smp-pvp-mod-0.3.0-mc1.21.11`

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
- Sculk Sword — Blind Zone: main-hand right-click; other players in 20 blocks
  receive Glowing and Darkness for 10 seconds; 50-second cooldown.
- Sculk Sword — Sound Resonance: Shift + main-hand right-click; consumes stored
  charge and hits other eligible players within 6 blocks and line of sight.
  - Charge is gained only while carrying the Sculk Sword and taking actual
    health loss from another player.
  - Each 1.0 health point actually lost adds 5 energy, up to 150.
  - Damage formula: `2 + energy / 25` health points (2 health points = 1 heart).
  - At 150 energy the wave deals 8 health points (4 hearts) before target armor.
  - Default cooldown: 10 seconds. Charge is consumed when the ability activates.

## Configuration

The game creates `config/hunt-smp-pvp.json` inside the active Minecraft instance
folder on first launch. Stop the game before editing it, save valid JSON, then
restart Minecraft to apply the changes.

Sound Resonance settings:
- `sculkResonanceEnergyPerHealthPoint`: energy gained per real health point lost (default 5.0).
- `sculkResonanceMaxEnergy`: energy cap (default 150).
- `sculkResonanceBaseDamage`: base damage (default 2.0).
- `sculkResonanceDamagePerEnergy`: damage per energy (default 0.04).
- `sculkResonanceRadius`: shockwave radius (default 6 blocks).
- `sculkResonanceCooldownSeconds`: cooldown (default 10 seconds).

The formula is calculated as `base damage + stored energy * damage per energy`.
The defaults are equivalent to `2 + energy / 25`.

Other listed abilities and TNT minecart mechanics are still under development.

See:
- [Architecture](docs/ARCHITECTURE.md)
- [Implementation roadmap](docs/ROADMAP.md)

## Build
Open the project in IntelliJ IDEA using JDK 21, then run Gradle task `build`.
The output JAR is written to `build/libs/`.
