## 26.1.2-8
- fix: stop logging deaths of named mobs killed by the Soul Harvest fake player
- fix: skip backed up Loot Extractors when distributing drops so a full destination doesn't lag the server
- fix: use insert for Sophisticated Storage and track when the Loot Extractor is backed up

## 26.1.2-7
- feat: filter setting copying/pasting for Loot Extractor using the Filter Item
- feat: add Spawn Pad config to spawn mobs while the chunk is loaded or within a set player range
- feat: config option for spawn pads to spawn mobs as natural spawns so Apotheosis invaders can spawn
- feat: add notice plates for messages from the mod
- feat: add lag protection to Rift Pad to void mobs teleporting to a crowded Destination Pad

## 26.1.2-6
- refactor: allow Charcoal in the Soul Crystal recipe using the coals tag
- refactor: allow recipes to accept Soul Sand or Soul Soil in place of only Soul Soil
- fix: Thaumaturge aspect orbs are voided when a mob is killed by the Soul Harvest Altar
- feat: EvilCraft support to stop Vengeance Spirits from spawning on Soul Harvest Altar kills
- feat: config toggle for voiding Aspect Orbs and preventing Vengeance Spirits
- feat: right click editing for Filters in Loot Extractor filter slots
- fix: reduce Soul Harvest Altar item absorb radius from 4 blocks to 1
- fix: update Soul Harvest Altar absorb items config comment to say adjacent blocks

## 26.1.2-5
- feat: add Expansion Rune upgrade slot to the Wisdom Vessel, doubling max level per rune
- fix: keep Expansion Runes when the block is broken

## 26.1.2-4
- feat: add Soul Ember fuel item, crafted or made by dropping 4x coal into Wraithfire
- feat: add Altar Pillar block
- feat: add Soul Brazier block
- refactor: compact item counts like 1.5k and 2M in the Soul Harvest Altar Jade tooltip
- feat: add Soul Lamp block
- fix: sync Rift Pad teleports to clients (no longer visible when teleporting short distances)
- fix: prevent Rift Pad from teleporting entities in their first few ticks after spawning
- fix: prevent Spawn Pad mobs from spawning inside blocks (damn slimes glitching though blocks)
- refactor: lower Soul Harvest Altar attack damage from 20 to 15
- feat: add Hushed Mask block to silence mob idle and death sounds and death puffs in a 5x5 in front of it
- feat: add Hushed Mask settings screen
- feat: mute Fake Player attack sounds on entities hushed by the Hushed Mask
- feat: allow Soul Harvest Altar to link multiple Wisdom Vessels and fill them in order

## 26.1.2-3
- fix: prevent zombies from spawning reinforcements when attacked by the Soul Harvest Altar
- feat: add Stairs, Slab, and Wall variants for Altar Bricks and Soul Altar Bricks
- feat: add mob variant randomization for spawned entities
- fix: improve spawn timing logic for SpawnPadBlock based on neighbor signal
- fix: expand Soul Harvest Altar attack area down to include mobs level with the altar (woops)

## 26.1.2-2
- Added the 'Soul Bloom Seed' and 'Soul Bloom' block to spawn passive mobs
- Added Bloom Burst and Bloom Petal particles for when a mob spawns on a Soul Bloom block
- Added Rift Warp particle when an entity is teleported away from a Rift Pad
- Added Arrival Ring particle for when an entity arrives at a Destination Pad
- Added Binding Rune, Binding Flash, and Soul Smoke particles
- Added Soul Ritual Shrine block to convert mobs into their spawn egg

## 26.1.2-1
- Initial release