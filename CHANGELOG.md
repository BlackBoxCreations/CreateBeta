# Create Beta changelog · Minecraft 26.4.1

Newest release first.

---

## 6.0.10-4 &nbsp;·&nbsp; 22 December 2026

> **In short:** Create's settings can now be changed in the game, and a way to duplicate items is gone. Update servers
> and players together, this version doesn't mix with older ones.

### Added

- **Config screens.** Press "Configure..." in Create's menu to change every client, common and server setting without
  editing files. You can search with Ctrl+F, set single values or everything back to default, and nothing is saved
  until you say so. The screens also open from the mod list on NeoForge and from Mod Menu on Fabric.
- **Server settings from inside the game.** Operators can change Create's server settings while playing. The new values
  are saved on the server and sent to everyone. Other players can look at them but not change them.
- **Addon settings.** Addons that use Create's config system show up in the same screens, and their server settings now
  reach everyone who joins.
- **A backup for the first download.** When GitHub is down, blocked or too slow, Create's textures, models and sounds now
  come from Modrinth instead.
- **A window for the download.** When the files aren't there yet, the title screen shows how far the download is and what went
  wrong, if anything did. You can retry, cancel and play without the files, quit, or press "Select Jar" and take them from
  a jar of the original mod you already have. Dropping the jar onto the window works too.

### Changed

- **A slow connection no longer holds up the game.** The game waits five seconds for the download at most. Files that
  come in later are loaded on the title screen, without a restart.
- **Downloaded files have a new folder.** Create's textures, models and sounds are now kept in `config/createbetacache`. They
  download again once after the update. You can delete the old `config/createbeta` folder.

### Fixed

- **Invisible moving parts on Intel graphics.** Chests, shafts, cogwheels and other moving parts could vanish on some Intel
  graphics chips, coming and going as you moved around. They now always show.
- **Duplicated items.** When a funnel on a contraption was set to an exact amount and had to take it from more than one
  chest, the first chest kept its share and those items were doubled.
- **Exact amounts skipped.** The same funnels gave up when there was too little of the first item they found, even if there was
  enough of another one further on.
- **Crushing wheels.** They ignored mobs and dropped items that fell between them. Both are crushed again.
- **Memory written past its end.** With Flywheel on, every frame wrote four bytes too many, which could crash the game or cause
  odd glitches.
- **Uneven button fades.** The glow and color changes of buttons in Create's screens used the wrong frame timing.
- **Lava next to honey or chocolate on NeoForge.** It did nothing. Now it hardens to obsidian, limestone or scoria, as on
  Fabric.
- **Silent block breaking.** Blocks broken by drills and saws, and parts such as belts, encased shafts, brackets and copycats,
  broke or changed without a sound. You hear them again.
- **Lost deployer items.** Clicking a deployer on a moving contraption a second time no longer makes the item it holds disappear.
- **Damaged schematics.** A broken or cut-off schematic file could crash the game, or the server it was uploaded to. It is
  now treated as an empty schematic, and the log says why.
- **Structure voids in saved schematics.** They were saved as blocks to be built. They become air again.
- **Crash at launch with Shoulder Surfing.** The two mods can be used together now.
- **Tutorials of addons without blocks.** Ponder scenes saved in an older Minecraft version showed only their text. They are
  now upgraded when they load.
- **Mixed versions on Fabric.** A Fabric server now turns away players whose Create version differs from its own and
  tells them which one to install. NeoForge already did this.

### For mod developers

- `new BaseConfigScreen(parent, modId)` opens the screens for any mod that makes its files with `Builder.create`. Register
  it as your `IConfigScreenFactory` or Mod Menu screen.
- `ConfigRegistry` finds the config files of all mods. `Builder` has `getRootSection`, `getEntry`, `edit` and `reload`, and
  keeps comments, defaults and ranges, so settings can be listed and changed by path.
- `ContraptionHandlerClient.getRayInputs` takes only the player again, as in Create 6.0.10.
- Forms of Create 6.0.10 that exist again beside the new ones: `PonderScene.getWorld`,
  `SuperByteBuffer.renderInto(PoseStack, VertexConsumer)`, `AllTags.commonBlockTag` and `commonItemTag`, and
  `ServerChainConveyorHandler.handleTTLPacket` and `handleStopRidingPacket` with only the player.
- Put `ConfigAnnotations` in a setting's comments to show hexadecimal numbers, ask for a relog or restart, or run a command
  after saving.
- Server config files made with `Builder.create` are synced on join and reloaded with `/reload`.
- Addons can have their blocks and entities from 1.21.1 worlds upgraded along with Create's: call
  `LegacyCreateDataFix.addNamespace(modId)` while your mod loads.
- Addons can have their assets downloaded on the first start instead of shipping them. Put the list in your jar as
  `createbeta/assets.manifest`; `AssetManifest` describes the format.
- Some code changed, so addons built against 6.0.10-3 that use it need an update. `CreateAssets.folder()` is now
  `folder(modId)` and returns an `AssetFolder`, `serverLanguage()` is now `serverLanguages()`, and `isModPack` is replaced
  by `foldersOf(packId)`. `IPlatformHelper.openModFile` takes a mod id first. `AssetManifest` now holds a folder name, its
  entries and a checksum.

---

## 6.0.10-3 &nbsp;·&nbsp; 20 December 2026

> **In short:** We are now compliant with Create's license.

### Changed

- **No more bundled Create assets.** Create's textures, models, sounds and other assets aren't packed into the
  Create Beta jars anymore and theyre feteched for each user on their behalf in compliance with Create's license.

---

## 6.0.10-2 &nbsp;·&nbsp; 20 December 2026

> **In short:** Create Beta comes to Minecraft 26.4.1, on Fabric and NeoForge.

Everything from the 26.4 release is here. Worlds from 26.4, and from Create 6.0.10 on Minecraft 1.21.1, open on both
loaders. As usual, back up your worlds first.

If you play on 26.4.1, use this file. NeoForge 26.4.1 removed a method the 26.4 file calls to colour fluids shown as
items, so the 26.4 file can crash when it draws one.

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
| Sodium | Works | Works |
| Iris | Works with 1.12.5 or newer (older versions crash on 26.4.1) | Works with 1.12.5 or newer |
| ImmediatelyFast | Works | Waiting for a 26.4.1 build |
| JEI | Waiting for a 26.4.1 build | Waiting for a 26.4.1 build |
| Xaero's World Map, JourneyMap (train map) | Works | Waiting for new versions of those mods |
| REI, CC: Tweaked | Waiting for a 26.4.1 release | Waiting for a 26.4.1 release |

### For mod developers

- Built against NeoForge 26.4.1.3-beta and Fabric API 0.170.0.
- `PoseStack` implements `PoseStackAffineExtension` in a real NeoForge install too, so `rotateZCentered` and the
  other helpers work outside the dev environment.
- The addon-facing API is unchanged from the 26.3 and 26.4 releases.
