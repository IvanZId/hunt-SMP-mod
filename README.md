# Hunt SMP PvP Mod

A Fabric mod for Minecraft Java 1.21.11.

## Versioning

The mod version is maintained in `gradle.properties` as `mod_version`.
Every build produces a versioned JAR, for example:

`hunt-smp-pvp-mod-0.3.3.jar`

GitHub Actions names downloadable artifacts with both mod and Minecraft
versions, for example:

`hunt-smp-pvp-mod-0.3.3-mc1.21.11`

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
  receive Glowing and Darkness for 10 seconds; 50-second cooldown. Plays a
  Warden sonic-boom sound when activated successfully.
- Sculk Sword — Sound Resonance: Shift + main-hand right-click starts a charge.
  - Default charge time: 1.5 seconds. The client smoothly zooms in and plays
    the Warden sonic charge sound while the server counts down.
  - When the timer ends, the server fires a narrow sonic beam along the player's
    current look direction. The first valid player or solid block stops it.
  - Default range: 24 blocks. A miss still consumes the charge and starts the
    10-second cooldown; switching away from the Sculk Sword cancels charging
    without spending energy.
  - A successful hit does not display a chat/action-bar notification.
  - Charge is gained only while carrying the Sculk Sword and taking actual
    health loss from another player: 5 energy per 1.0 health point, up to 150.
  - Damage formula: `2 + energy / 25` health points (2 health points = 1 heart).
    At 150 energy the shot deals 8 health points (4 hearts) before target armor.
- Sculk Sword — Call of the Abyss: press Q while holding the sword in the
  main hand to launch a visible sculk projectile in the look direction. The
  projectile travels up to 16 blocks, stops at solid blocks, and pulls the
  first player it touches strongly toward the caster. It can be fired even
  when no players are nearby; cooldown 45 seconds. Q does not drop the sword
  in-world, while dropping it through the inventory screen remains possible.

## Configuration

The game creates `config/hunt-smp-pvp.json` inside the active Minecraft instance
folder on first launch. Stop the game before editing it, save valid JSON, then
restart Minecraft to apply the changes.

Sound Resonance settings:
- `sculkResonanceEnergyPerHealthPoint`: energy gained per real health point lost (default 5.0).
- `sculkResonanceMaxEnergy`: energy cap (default 150).
- `sculkResonanceBaseDamage`: base damage (default 2.0).
- `sculkResonanceDamagePerEnergy`: damage per energy (default 0.04).
- `sculkResonanceChargeDurationTicks`: charge duration (default 30 ticks / 1.5 seconds).
- `sculkResonanceZoomFactor`: charged camera FOV multiplier (default 0.60).
- `sculkResonanceRange`: directional shot range (default 24 blocks).
- `sculkResonanceCooldownSeconds`: cooldown (default 10 seconds).

The formula is calculated as `base damage + stored energy * damage per energy`.
The defaults are equivalent to `2 + energy / 25`.

Amethyst Dagger abilities and TNT minecart mechanics are still under development.
The new ability input and pull behavior still require in-game multiplayer verification.

See:
- [Architecture](docs/ARCHITECTURE.md)
- [Implementation roadmap](docs/ROADMAP.md)

## Build
Open the project in IntelliJ IDEA using JDK 21, then run Gradle task `build`.
The output JAR is written to `build/libs/`.
