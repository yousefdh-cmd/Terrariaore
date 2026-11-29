# Terraria Ores and Tools (NeoForge 1.21.1)

Requires only NeoForge 1.21.1.

- 17 ores (Tin, Lead, Silver, Tungsten, Fossil, Platinum, Meteorite, Demonite, Crimtane, Hellstone, Cobalt, Palladium, Mythril, Orichalcum, Adamantite, Titanium, Chlorophyte). Raw items smelt (furnace or blast furnace) into bars. Fossil Ore drops Sturdy Fossil and only spawns in deserts. Meteorite spawns on the surface.
- 40 tools: pickaxes, drills, Pickaxe Axe, Drax, Spectre Digging Claw, Reaver Shark, Picksaw. Mining speed and damage are the numbers from tools.txt (damage is the total shown in game).
- Mining tiers: every ore needs a minimum tier (see data/oremod/tags/block/incorrect_for_tier_N.json). Vanilla pickaxes: stone = tier 1, iron = 2, diamond = 3 to 5, netherite = all.
- Sun Golem: husk with full netherite armor, spawns very rarely in deserts at night, 59 damage, behaves like 10000 health (1000 health, takes 10% damage), always drops the Picksaw.
- Luminite Bar: 2 per Ender Dragon kill. Souls: Wither (Fright), Elder Guardian (Might), rare from Wither Skeletons and Endermen. Ectoplasm: rare from any hostile mob and from all chests. Fragments, Hallowed Bar, Bone, Candy Cane and Reaver Shark are found in chests (see OreEvents.java).

All numbers are in src/main/java/com/oremod/Defs.java and the data folder.
Build: `gradle build` (Java 21).
