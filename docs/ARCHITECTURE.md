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
│   │   ├── cooldown/               # per-player, per-ability cooldown state
│   │   ├── sculk/                  # Sculk Sword abilities
│   │   └── amethyst/               # Amethyst Dagger abilities
│   ├── combat/                     # damage, armor, status effects, target rules
│   ├── health/                     # inventory-derived max-health passive
│   └── minecart/                   # TNT minecart stacking and explosion rules
├── network/                        # client requests and server responses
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
    ├── models/item/
    ├── textures/item/
    ├── textures/entity/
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

### Cooldowns and anti-abuse

Cooldowns are keyed by player UUID and ability ID. Different abilities have
independent cooldowns. Do not clear cooldown state when a player disconnects.
The eventual persistence adapter should save expiry timestamps in world/player
persistent data if cooldowns must survive a complete server restart.

Every activation must be validated on the server: player state, ownership or
held-item requirements, cooldown, valid target, range, line of sight and
team/friendly-fire policy. Client packets are requests, never trusted commands.

### Passive health

The health calculator counts unique weapon types, not duplicate copies of the
same weapon. Current balance:
- one weapon type: +4 health points (+2 hearts)
- two weapon types: +8 health points (+4 hearts)
- three or more weapon types: +10 health points (+5 hearts)

The future Minecraft attribute adapter must use one stable modifier identity,
reconcile the current modifier instead of stacking it, and react to inventory
changes, respawn and dimension/player lifecycle events.

### TNT minecarts

The minecart feature owns stacking, stack serialization and arrow-triggered
explosion behavior. The no-block-damage rule applies only to the arrow-triggered
explosion path. Other vanilla detonation paths must remain unchanged.

## Incremental implementation order

1. Register custom items and verify they appear in-game.
2. Add the inventory-derived health attribute adapter.
3. Add cooldown service integration and activation validation.
4. Implement abilities individually, with server-side tests where practical.
5. Add TNT minecart stacking and the special arrow-triggered explosion path.
6. Add client HUD, tooltips, custom models, textures, sounds and particles.

Each feature should be committed independently and keep the build green.
