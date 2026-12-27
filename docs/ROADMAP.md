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
- [ ] Create dedicated pixel-art textures for both weapons
- [ ] Refine 3D geometry, silhouette, UV layout and in-hand scale
- [ ] Check model appearance in GUI, first person and third person

## Phase 3 — Ability framework
- [x] Server-side right-click activation entry point
- [x] Per-player, per-ability cooldown check
- [x] Sculk Sword — Blind Zone
- [x] Shift + right-click dispatch for Sound Resonance
- [x] Track actual PvP health loss while carrying the Sculk Sword
- [x] Cap resonance energy at 150 and configure gain per health point
- [x] Sound Resonance damage formula and directional sonic shot
- [x] Timed charge, charge sound and smooth client-side camera zoom
- [x] Server-side aim direction, first-hit targeting and block collision
- [ ] Persist cooldown and energy through a full server restart
- [ ] Add offhand weapon activation tracking
- [ ] Implement Sculk Sword — Call of the Abyss
- [ ] Implement all Amethyst Dagger abilities
- [ ] Multiplayer test: damage attribution, shield, absorption, armor and cooldown

## Phase 4 — TNT minecarts
- [ ] Stack up to the configured maximum of 3
- [ ] Persist stack count through save/load
- [ ] Arrow-triggered explosion damages entities but does not break blocks
- [ ] Keep all other vanilla explosion paths unchanged

## Phase 5 — Client presentation
- [ ] Compact readable cooldown HUD
- [x] Initial ability descriptions in item tooltips
- [ ] Dedicated pixel-art weapon textures
- [ ] More detailed 3D model geometry
- [ ] Vanilla-style particles and sounds

## Phase 6 — Release hardening
- [ ] Dedicated-server test
- [ ] Multiplayer test with two or more players
- [ ] Config validation tests
- [ ] Verify no client-side authority over combat state
- [ ] Build release JAR and document installation
