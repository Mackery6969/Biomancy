# Changelog

## [2.9.8.11] - 2026-12-05

### Fixed

- Fixed items from not being able to be enchanted in survival mode, due to the items not having the proper tags set on them. ([Mackery6969/Biomancy#75](https://github.com/Mackery6969/Biomancy/issues/75))
- Fixed the inventory item border from showing on non-biomancy items, as the border was never properly removed. ([Mackery6969/Biomancy#72](https://github.com/Mackery6969/Biomancy/issues/72))
- Fixed the primal energy supply config of the Primordial Cradle being ignored, where the flesh veins created charge out of nothing and kept spreading forever after a single feeding, even when set to limited ([Mackery6969/Biomancy#70](https://github.com/Mackery6969/Biomancy/issues/70))
- Fixed it so Bioforge recipes will properly remove the required items from its slots. (Occasional Bug) ([#202](https://github.com/Elenterius/Biomancy/issues/202))
- Fixed armor layering from glitching out when wearing a biomancy chestplate or a biomancy helmet. ([#193](https://github.com/Elenterius/Biomancy/issues/193))
- Fixed the player head recipe to properly give the correct UUID of the player head being crafted, instead of always giving the default UUID of a player head. ([#195](https://github.com/Elenterius/Biomancy/issues/195))

### Changed

- Changed armor to properly have armor tags. ([#212](https://github.com/Elenterius/Biomancy/issues/212))

### Added

- Added the ability for the primordial cradle to spread to sable sublevels. ([Mackery6969/Biomancy#71](https://github.com/Mackery6969/Biomancy/issues/71))

### Known Issues

- The cradle eye glitches with some shaders, causing it to not render properly. This seems to be an issue with the shader itself. ([#112](https://github.com/Elenterius/Biomancy/issues/112))

## [2.9.8.10] - 2026-11-04

### Fixed

- Fixed essences and membranes from not being visible due to no render layer being set for them. ([Mackery6969/Biomancy#66](https://github.com/Mackery6969/Biomancy/issues/66))

## [2.9.8.9] - 2026-11-03

### Fixed

- Primal orfices now properly generate in the flesh mound, allowing for proper acid generation. ([Mackery6969/Biomancy#63](https://github.com/Mackery6969/Biomancy/issues/63))
- Sable sublevels with flesh veins from falling through the world. ([Mackery6969/Biomancy#61](https://github.com/Mackery6969/Biomancy/issues/61))

## [2.9.8.8] - 2026-10-01

### Fixed

- Fixed the Primordial Cradle from causing memory leaks ([[Mackery6969/Biomancy#27](https://github.com/Mackery6969/Biomancy/issues/27)]).
- Fixed a Neoforge security vulnerability where hackers could trigger denial-of-service attacks in a minecraft server.

## [2.9.8.7] - 2026-09-24

### Fixed

- Fixed the primal energy supply config of the Primordial Cradle being ignored, where the flesh veins created charge out of nothing and kept spreading forever after a single feeding, even when set to limited ([#20](https://github.com/Mackery6969/Biomancy/issues/20)).
- Fixed a crash when the world saved while a mined Primordial Cradle, Bio-Forge, Digester or Decomposer was in the inventory, which also deleted the item after relogging ([#19](https://github.com/Mackery6969/Biomancy/issues/19)).

### Added

- Added all of the full block membranes to Aeronautics' `#aeronautics:airtight` block tag, so they can be used as a balloon envelope ([#23](https://github.com/Mackery6969/Biomancy/issues/23)).

## [2.9.8.6] - 2026-09-21

### Fixed

- Fixed the Primordial Cradle from consuming the wrong items, including non food items, when attempting to feed it.
- Fixed the structures from not generating properly in the world, they were locatable but not actually generating.

### Changed

- Changed the Bio-Forge to no longer rely on advancements to unlock recipes. Crafting a recipe now unlocks it directly, the same way vanilla's stonecutter and smithing table do, so recipes still unlock on worlds with advancements disabled.
- Changed `doBioForgeRecipeProgression` to default to `false`, matching vanilla's `doLimitedCrafting` game rule. Existing configs keep their current value.

## [2.9.8.5] - 2026-09-19

### Fixed

- Fixed the absorption serum from not actually giving any absorption hearts when used.
- Fixed the frenzy serum from causing the UI to not display properly when used.

### Changed

- Changed it so the growth and shrinking serums will not be obtainable unless Pehkui is installed, as Pekhui is required for the serums to work properly.

### Added

- Added more interaction with the Sable sublevels, allowing for spreading on a sublevel to branch out to nearby blocks and other sublevels.

## [2.9.8.4] - 2026-09-19

### Fixed

- Fixed a crash related to how Lithium handled fluids ([#7](https://github.com/Mackery6969/Biomancy/issues/7)).
- Fixed the durability meter of the gunblade to properly display ([#6](https://github.com/Mackery6969/Biomancy/issues/6)).
- Fixed a crash related to the flesh veins.

### Added

- Added better debugging for recipes that fail to load.

## [2.9.8.3] - 2026-09-18

### Fixed

- Fixed the primordial cradle not being able to replace any blocks or spread to any blocks in the world.

## [2.9.8.2] - 2026-09-17

### Added

- Added support for Bio-Factory; a create mod addon.

## [2.9.8.1] - 2026-09-08

_Initial release._

[2.9.8.10]: https://github.com/Mackery6969/Biomancy/releases/tag/v2.9.8.10
[2.9.8.9]: https://github.com/Mackery6969/Biomancy/releases/tag/v2.9.8.9
[2.9.8.8]: https://github.com/Mackery6969/Biomancy/releases/tag/v2.9.8.8
[2.9.8.7]: https://github.com/Mackery6969/Biomancy/releases/tag/v2.9.8.7
[2.9.8.6]: https://github.com/Mackery6969/Biomancy/releases/tag/v2.9.8.6
[2.9.8.5]: https://github.com/Mackery6969/Biomancy/releases/tag/v2.9.8.5
[2.9.8.4]: https://github.com/Mackery6969/Biomancy/releases/tag/v2.9.8.4
[2.9.8.3]: https://github.com/Mackery6969/Biomancy/releases/tag/v2.9.8.3
[2.9.8.2]: https://github.com/Mackery6969/Biomancy/releases/tag/v2.9.8.2
[2.9.8.1]: https://github.com/Mackery6969/Biomancy/releases/tag/v2.9.8.1
