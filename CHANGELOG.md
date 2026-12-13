# Create Beta changelog · Minecraft 26.3

Newest release first.

---

## 6.0.10-2 &nbsp;·&nbsp; 13 December 2026

> **In short:** NeoForge no longer crashes in Ponder, and Flywheel is drawing your machines again.

### Fixed

- **Ponder crash on NeoForge.** Opening Ponder for the deployer, the press and a few other machines closed the game
  with a `NoSuchMethodError`. Thanks to the player who reported it on the issue tracker.
- **Flywheel stayed off.** Flywheel switched itself off quietly while the game started, so shafts, cogs, belts and
  other moving parts were drawn the slow way. Big factories should run noticeably smoother now.

### For mod developers

- `PoseStack` now implements `PoseStackAffineExtension` in a real NeoForge install too, so `rotateZCentered` and the
  other helpers work outside the dev environment.
