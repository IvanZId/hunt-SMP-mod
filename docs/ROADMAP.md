# Implementation Roadmap

A feature is not considered complete until it compiles and its behavior has been
verified in a development client or dedicated server.

## Phase 1 — Foundation
- [x] Fabric project for Minecraft 1.21.11
- [x] CI build workflow
- [x] Validated JSON configuration
- [x] Package boundaries and core rule services
- [ ] Verify development client launch from IntelliJ

## Phase 2 — Items and passive health
- [x] Register Sculk Sword and Amethyst Dagger
- [x] Add localized names and ability tooltips
- [x] Add first custom cuboid item model pass
- [x] Apply +2 / +4 / +5 heart bonus for 1 / 2 / 3+ weapon types
- [ ] Test moving, dropping, transferring, death and respawn in-game
- [ ] Replace temporary vanilla block textures with dedicated weapon textures

## Phase 3 — Ability framework
- [ ] Server-side activation pipeline
- [ ] Persist cooldown expiry by player UUID
- [ ] Validate range, line of sight, target and weapon ownership
- [ ] Add each ability separately and test its cooldown

## Phase 4 — TNT minecarts
- [ ] Stack up to the configured maximum of 3
- [ ] Persist stack count through save/load
- [ ] Arrow-triggered explosion damages entities but does not break blocks
- [ ] Keep all other vanilla explosion paths unchanged

## Phase 5 — Client presentation
- [ ] Compact readable cooldown HUD
- [x] Initial ability descriptions in item tooltips
- [ ] Refine custom 3D models and textures
- [ ] Vanilla-style particles and sounds

## Phase 6 — Release hardening
- [ ] Dedicated-server test
- [ ] Multiplayer test with two or more players
- [ ] Config validation tests
- [ ] Verify no client-side authority over combat state
- [ ] Build release JAR and document installation
