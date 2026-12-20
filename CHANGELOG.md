# LegendGear Returns Changelog (1.2.0+)
## 1.4.0
### Added
- Added spell system [WIP].
---
## 1.3.0
### Update Notes
Expanded Events and MixinBooter 10.7+ are now required for this mod to run.
### Added
- Added sounds for when zooming in and out with the Spotting Scope.
- Added a new animation when getting revived by the Phoenix Feather or Phoenix Charm.
- Added recipes for filling and emptying Bomb Bags and Quivers.
- Added a config option to disable Bomb Bag and Quiver fill recipes.
### Changed
- Improved sprinting with the Whirlwind Boots on liquids, you will no longer randomly burn when sprinting on lava.
- Mobs carried by the Titan Band will no longer damage the carrier.
- Improved rainbow transition and added a fade out effect to the Spotting Scope's ping entity.
- Magic Boomerangs can now pick up multiple items at a time, the Training Boomerang will still retain the old behavior.
- Improved Ender Medallion's visuals.
- Restored Aero Amulet's original particles, they will briefly show up each time the player is hit with an arrow.
- Restored Aero Amulet's original arrow reflection ability.
- Restored Magic Mirror's first person render (sword block) while it's being used.
- Ported original Bomb Bag behavior, this means it will no longer utilize durability for the amount of bombs it has.
- Bomb Bags and Quivers will now show a number on their inventory icons indicating the amount they have stored.
- Restored the original bomb arrows, they will also no longer be set on fire.
- Reworked Quiver, it will no longer utilize durability for the amount of arrows it has.
- Firing arrows from a Quiver will now take arrows directly from it rather than spawn an arrow in the inventory.
- The Quiver can now have priority over special arrows depending on where it is on your hotbar, similar to how vanilla arrows work.
- Improved Hookshot, it should now be more responsive than it was previously.
- Starglass Sword and Ender Medallion augment will now deal 2x the amount of damage when they deal a critical hit.
- Medallion Augments will now display an icon on the tooltip.
### Fixed
- Fixed bomb flowers, clay urns, and sword pedestals connecting to fences and walls.
- Fixed Whirlwind Boots sprinting speed being slower and inconsistent compared to the original LegendGear.
- Fixed choppy boomerang animation.
- Fixed mobs carried by the Titan Band being directly on top of the player's head rather than floating.
- Fixed the position of the augment charging particles when moving.
- Fixed Spotting Scope's vignette effect not working when equipped on the off-hand slot.
- Fixed Spotting Scope's first person rotation when equipped on the off-hand slot.
- Fixed odd behavior when boomerangs are used from the off-hand slot, which now allows you to properly dual wield boomerangs if you wanted to.
- Fixed boomerangs being duplicated when thrown from the off-hand slot while in Creative mode.
- Fixed the positioning of particles emitted from Infused Star Piece, Magic Mirror, Magic Powder, Medallions, and Starbeam Torch.
- Fixed Prismatic XP Orb render on third person mode.
- Fixed Fallen Star sliding when an explosion occurs next to it.
- Fixed broken rainbow transition on starbeam torch grind rails.
---
## 1.2.3
### Added
- Added config option to make recovery hearts only heal when the player isn't at full health.
- Added config list to control what dimensions Falling Stars can spawn in.
### Changed
- Whirlwind Boots will now allow you to run on liquids like in the original LegendGear.
### Fixed
- Fixed recovery hearts not healing.
---
## 1.2.2
### Update Notes
Thanks to all the people who reported bugs to us!
### Added
- Added config options to disable emerald shard and emerald piece pickup sounds.
### Changed
- Improved heart pickups.
### Fixed
- Fixed special pickup sounds not playing when the player's inventory is full but the hotbar still has space.
- Fixed boomerang raytrace edge-case crash.
- Fixed boomerang end crystal crash.
- Fixed caltrops connecting to fences and walls.
- Fixed Feather Charm unintentionally affecting items from other mods like slime boots from Tinkers' Construct.
- Fixed caltrops model being inconsistent with older LegendGear versions.
- Fixed Falling Stars spawning in other dimensions unintentionally like the Nether.
---
## 1.2.1
### Fixed
- Fixed Null Medallion not being craftable (whoops!).
---
## 1.2.0
### Update Notes
As of this version, all content from LegendGear 1 (1.5.2) has now been completely ported to 1.12.2! Future updates will be fully focused on LegendGear 2 (1.7.10) content.
### Added
- Added Medallion Augmentation, combine medallions with your tools on the crafting grid to give them a special ability! Simply right-click to charge and then left-click (right-click again if it's an offhand tool) when fully charged to activate.
  - Earth: Causes a shockwave around you that knocks back mobs. Deals the damage of your tool multiplied by 1.5.
  - Ender: Teleports to the mob you're looking at (even through walls!) but you will be teleported back after hitting a mob or after at least three seconds has passed. You will always deal a critical hit while under this state.
  - Fire: Shoots a fiery projectile that burns mobs. Deals the damage of your tool.
  - Wind: Shoots a windy projectile that heavily pushes nearby mobs, items, and experience orbs. Deals no damage.
- Added the Null Medallion, it can be used to remove the currently applied medallion augment from a tool.
- Added Dungeon Locks and Dungeon Keys that are available in six different varieties (Iron, Gold, Diamond, Emerald, Obsidian, and Boss)! Dungeon locks are completely unbreakable and can only be opened with the matching key. They currently cannot be encountered in survival but are available for adventure map creators and modpack creators.
### Changed
- Updated rarity of several items.
### Fixed
- Fixed particles from the Geo Amulet not properly displaying.
- Fixed the hitbox of the quakes caused by the Earth Medallion and the Geo Amulet.
- Fixed Fortune Cookies giving double the amount of messages.
---
