# Architecture

Target: Minecraft Java 1.21.11, Fabric, Java 21.

The project is intentionally organized by gameplay feature and responsibility.
New mechanics should be added inside their owning package; the Fabric entrypoint
must remain a small composition root.

## Package layout

```text
dev.huntsmp.pvp/
├── HuntSmpPvpMod.java              # Fabric entrypoint; startup wiring only
├── config/                         # JSON model, validation, load/save
├── content/
│   ├── item/                       # shared item registration helpers
│   └── weapon/                     # weapon IDs, item definitions, registration
├── gameplay/
│   ├── ability/
│   │   ├── activation/             # input routing and activation outcomes
│   │   ├── cooldown/               # per-player, per-ability cooldown state
│   │   ├── sculk/                  # Sculk abilities and charge tracking
│   │   └── amethyst/               # Amethyst Dagger abilities
│   ├── combat/                     # damage, armor, status effects, target rules
│   ├── health/                     # inventory-derived max-health passive
│   └── minecart/                   # TNT minecart stacking and explosion rules
├── network/                        # small synchronization payloads
├── client/
│   ├── hud/                        # compact cooldown HUD
│   ├── model/                      # client model/render registration
│   ├── zoom/                       # charge camera presentation
│   └── tooltip/                    # ability descriptions
└── mixin/client/                   # client-only renderer hooks
```

Resources follow the same feature IDs:

```text
src/main/resources/
├── fabric.mod.json
├── hunt_smp_pvp.mixins.json
└── assets/hunt_smp_pvp/
    ├── lang/
    ├── items/
    ├── models/item/
    ├── textures/item/
    ├── particles/
    └── sounds/
```

## Dependency rules

1. The entrypoint initializes services and registries; it does not contain game rules.
2. Config classes own configuration data and I/O. Gameplay classes receive/read a
   validated config object and never open JSON files themselves.
3. Item registration defines items and stable weapon identities. Ability behavior
   lives in gameplay packages, not inside the item registry.
4. Client code is presentation only. It may request an ability activation but
   cannot decide damage, cooldowns, target validity or health bonuses.
5. The server is authoritative for all gameplay state and validation.
6. Shared helpers must stay small. Avoid a giant `Utils` class and circular
   dependencies between feature packages.

## Gameplay boundaries

### Weapons and abilities

Each weapon has a stable `WeaponType`. Each ability has a stable `AbilityId`.
Ability implementations are separate classes grouped by weapon. This allows
adding a third weapon without rewriting the existing weapons.

### Activation and cooldowns

Input routing belongs to `AbilityActivationService`. It detects the equipped
weapon and input combination, then delegates to one ability implementation.
Individual abilities do not register global input listeners.

The server validates the player, weapon, target and cooldown before applying
gameplay effects. Client interaction events only request activation. A cooldown
is keyed by player UUID and ability ID; different abilities have independent
cooldowns. Current in-memory cooldowns survive reconnects while the same server
process runs, but do not yet persist through a full server restart.

### Sculk resonance charge and shot

Charge is awarded to the damaged player, not the attacker. The player must carry
the Sculk Sword in the main inventory or offhand. The tracker snapshots health
before a player-attributed hit and compares it with health immediately after the
hit. Only the actual decrease to the health bar counts: armor mitigation,
shields and absorption that prevent health loss do not grant charge. Charge is
capped at the configured maximum and is cleared on death or server shutdown.

Shift + main-hand right-click begins a server-timed charge. The server sends a
small S2C state payload that starts the client's charge sound and smooth FOV
zoom; the client cannot trigger or accelerate the shot. At the end of the timer,
the server uses the player's current look vector and casts a narrow ray. The
first eligible player hit receives damage; a solid block stops the ray. A miss
still spends the stored energy and cooldown. Switching away from the Sculk Sword
cancels the charge without spending energy.

The default formula is `2 + energy / 25` health points. Charge lasts 30 ticks
(1.5 seconds), the shot range is 24 blocks, and the camera FOV multiplier eases
toward 0.60. Cooldown is 10 seconds.

### Passive health

The health calculator counts unique weapon types, not duplicate copies of the
same weapon. Current balance:
- one weapon type: +4 health points (+2 hearts)
- two weapon types: +8 health points (+4 hearts)
- three or more weapon types: +10 health points (+5 hearts)

The health service uses one stable transient attribute modifier and reconciles
it instead of stacking duplicate modifiers.

### TNT minecarts

The minecart feature owns stacking, stack serialization and arrow-triggered
explosion behavior. The no-block-damage rule applies only to the arrow-triggered
explosion path. Other vanilla detonation paths must remain unchanged.

## Incremental implementation order

1. Register custom items and verify they appear in-game.
2. Add inventory-derived max-health behavior.
3. Add activation routing and implement abilities one at a time.
4. Add TNT minecart stacking and the special arrow-triggered explosion path.
5. Add client HUD, tooltips, custom models, textures, sounds and particles.

Each feature should be committed independently and keep the build green.
