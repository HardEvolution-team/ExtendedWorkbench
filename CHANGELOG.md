# Changelog

## 1.0.2
- ArchaicLib now downloads the original automatically from CurseForge (Extended Workbench v1.1.10.2, file 4581114); the 1.7.10 jar is still accepted if already present.

## 1.0.1
- Joined crafting tables now get the original 1.7 top textures (top0..top3) again. Each table pairs with its first neighbouring table (-x, -z, +x, +z, as in 1.7) when that table picked it back, so pairs in rows or groups of tables are stable. Render only, nothing is saved to the world.

## 1.0.0
- First release of the 1.12.2 (Cleanroom) port of Extended Workbench 1.2.0.4 by Naruto1310. Requires ArchaicLib 1.53.0+ and the original 1.7.10 jar in `archaic_originals/` (textures).
- Two crafting tables side by side open the 3x6 extended grid. The vanilla crafting table is no longer replaced (the 1.7 mod swapped it with a coremod), so the joined tables keep the vanilla top texture.
- All 1.7 items: 25 extended tools, 16 armor pieces, bow (slow draw, super charge, bigger zoom), fishing rod (faster, chance for cooked fish), shears (more wool), flint and steel (longer burning fire, sets mobs on fire), extended compass with sign needles and its settings/help screen, extended map with 5 zoom levels, square update (map + diamond) and copying.
- Longer reach while holding extended items now uses the 1.12 reach attribute instead of the 1.7 coremod (block reach only).
- All 1.7 "extendedValues" multipliers are in the config. The extended hoe no longer keeps farmland wet longer (1.12 farmland has no extra moisture levels).
