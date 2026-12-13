# Create Beta changelog · Minecraft 26.4

Newest release first.

---

## 6.0.10-2 &nbsp;·&nbsp; 13 December 2026

> **In short:** Create Beta comes to Minecraft 26.4, on Fabric and NeoForge.

Everything from the 26.3 release is here. Worlds from Create 6.0.10 on Minecraft 1.21.1 still open on both loaders. As usual backup your worlds before doing so.

### Fixed

- **Ponder crash on NeoForge.** Opening Ponder for the deployer, the press and a few other machines no longer closes
  the game.
- **Flywheel stayed off.** Flywheel no longer switches itself off while the game starts, so moving parts get its fast
  rendering again.
- **Expired schematics.** The schematicannon accepts a freshly loaded schematic instead of calling it expired.
- **Blueprints on floors and ceilings.** Placing a crafting blueprint on a floor or ceiling no longer disconnects
  players.
- **Creative tabs without Fabric API.** The creative inventory stays on the page you picked when you resize the
  window.

### Compatibility

| Mod | Fabric | NeoForge |
| --- | --- | --- |
| Sodium, ImmediatelyFast | Works | Works |
| Iris | Works | Waiting for a 26.4 build |
| JEI | Works | Works |
| Xaero's World Map, JourneyMap (train map) | Works | Waiting for new versions of those mods |
| REI, CC: Tweaked | Waiting for a 26.4 release | Waiting for a 26.4 release |

### For mod developers

- `PoseStack` implements `PoseStackAffineExtension` in a real NeoForge install too, so `rotateZCentered` and the
  other helpers work outside the dev environment.
- The addon-facing API is unchanged from the 26.3 release.
                                             