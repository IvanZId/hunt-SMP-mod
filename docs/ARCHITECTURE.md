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
├── network/                        # future client/server UI packets
├── client/
│   ├── hud/                        # compact cooldown HUD
│   ├── model/                      # client model/render registration
│   └── tooltip/                    # ability descriptions
└── util/                            # small shared helpers only
```

Resources follow the same feature IDs:

```text
src/main/resources/
├── fabric.mod.json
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

### Sculk resonance charge

Charge is awarded to the damaged player, not the attacker. The player must carry
the Sculk Sword in the main inventory or offhand. The tracker snapshots health
before a player-attributed hit and compares it with health immediately after the
hit. Only the actual decrease to the health bar counts: armor mitigation,
shields and absorption that prevent health loss do not grant charge. Charge is
capped at the configured maximum and is cleared on death or server shutdown.

Sound Resonance uses Shift + main-hand right-click. It consumes all stored
charge after valid targets and cooldown are checked. The default formula is
`2 + energy / 25` health points. The default shockwave is a 6-block radial area,
requires line of sight, excludes the caster, spectators and creative players,
and respects the server's player-damage/team rules.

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
