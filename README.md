# Lemon Grit and Grind
***Tools that grow with you: earn experience, level up and spend upgrade points on modifiers, for Minecraft 26.4.1+***

## Requirements
- [NeoForge](https://neoforged.net/) for Minecraft 26.4.1+

## Overview
- Tools earn **experience** as you use them and **level up** over time
- Each level up earns **upgrade points**, spent on **modifiers** in the tool's own upgrade tree (Shift + Right Click)
- Tools have no level cap, and every point can be refunded in full to try a different build
- A tool's **head** decides what it can mine, and is upgraded separately from its level
- Better heads are unlocked by levelling the tool, so a tool has to prove itself before it can be upgraded
- Modifiers that change what blocks and mobs drop can be turned off in the config

## Features
### Tools
- Pickaxe, Axe, Shovel, Hoe, Sword and Spear, crafted like vanilla tools with **Flint** and sticks
- **Claymore** (new): a two-handed sword with no vanilla equivalent, crafted with 2 flint up the middle for the blade and a stick between 2 more for the guard. It hits harder and slower than a sword, for about the same damage over time, and instead of the sword's enchantments it only takes **Beheading**, Unbreaking and Mending
- Each tool with each head behaves exactly like the vanilla tool of that tier, spear charging included
- Every tool starts with a Flint head and is upgraded from there, rather than crafting a new tool for each tier
- The tooltip shows the tool's head, level, experience, upgrade points to spend, and the next head it can take
- Tools never break. A tool that runs out of durability stops at its last point and is **Broken** (shown in red in its tooltip):
  - It mines like a bare hand, hits like a fist, can't strip, till or make paths, and earns no experience
  - Its modifiers do nothing, except Mending, so it can still mend itself
  - Repair it in an anvil with its head's material (flint, copper, bronze, iron, steel or netherite), just like a vanilla tool. A new head also comes undamaged

### Tool Heads
- Every tool has a head that decides its mining tier, speed, **durability**, damage and repair material
- Every tool has its own heads (Copper Pickaxe Head, Copper Axe Head and so on), and each head only fits its own tool
- Heads are crafted with a **Pattern** for that tool and as much metal as the vanilla tool's head (pickaxe and axe 3, hoe and sword 2, shovel and spear 1), and the bigger Claymore takes 4. The pattern is given back, so each one only needs making once
- Patterns are crafted in the tool's own shape, with paper in place of the head
- Swap a head in any **crafting grid**, even the inventory's: the tool, its next head and a **Stick** to fit it on with, in any arrangement. No Smithing Table or iron needed, and the Stick comes from the `lemongritandgrind:head_bindings` item tag, so datapacks can change it
- A head can only be swapped for the next one up the ladder, and only once the tool has reached the head's level: one level per head
- Changing a head never resets the tool's level, experience or upgrades, and the new head comes undamaged
- The tool's texture and name change to match its head

| Level | Head | Made from | Mines like | Durability |
|---|---|---|---|---|
| 1 | **Flint** | The head every tool is crafted with | Wood, plus copper ore | 100 |
| 2 | **Copper** | Copper Ingots | Copper (adds iron, tin and lapis ores) | 190 |
| 3 | **Bronze** | Bronze Ingots | Copper, plus manganese ore | 225 |
| 4 | **Iron** | Iron Ingots | Iron | 250 |
| 5 | **Steel** | Steel Ingots | Diamond, taking its place | 1561 |
| 6 | **Netherite** | The Steel head for that tool and a Netherite Ingot (2 for the Claymore), no pattern needed | Netherite | 2031 |

- Each head's mining tier is a block tag (`lemongritandgrind:incorrect_for_<head>_tool`) that datapacks can change

### Style
- Everything in the mod uses the vanilla style: tools, heads, ingots, raw ores, ores and storage blocks are vanilla textures recolored for each material, heads are the vanilla tool without its stick, patterns are a blank map with the head traced on it, and alloys are vanilla ingots stacked

### Materials
- **Tin Ore** generates in the overworld alongside copper, in stone and deepslate, and needs a Copper head or better to mine
- **Manganese Ore**, a slightly pink metal, generates a little rarer and deeper, and needs a Bronze head or better to mine (vanilla tools need stone)
- Smelt the raw ores into **Tin Ingots** and **Manganese Ingots**; the raw ores and ingots all have storage blocks
- Both alloys are made the same way: craft 3 of the base metal with 1 of the other into 4 **Alloy**, which looks like the ingots stacked together, then cook it in a **Blast Furnace** into ingots
  - **Bronze Alloy:** 3 copper ingots and 1 tin ingot
  - **Steel Alloy:** 3 iron ingots and 1 manganese ingot
- Alloys take any item in the `c:ingots/...` tags, so other mods' tin and manganese work too

### Compatibility
- **LiteMiner:** every block in a vein earns the tool experience, not just the first. A broken tool can't vein mine, and one that breaks partway through a vein leaves the rest of it standing

### Config
- `tinEnabled` and `manganeseEnabled` (startup config): turn this mod's tin or manganese off, for example when another mod already adds it. The ore stops generating in new chunks and its items leave the creative tab

### Levelling
- Every action a tool is made for earns it **1 experience**, and nothing else does:
  - **Pickaxe, Axe, Shovel, Hoe:** breaking a block the tool is made for (a pickaxe earns nothing for dirt, and blocks that break instantly don't count), or changing a block with its right-click action: stripping, scraping and unwaxing with an axe, making paths with a shovel, tilling with a hoe
  - **Sword, Spear, Claymore, Axe:** a hit that actually hurts a mob, swings and spear stabs alike, so an axe earns from both chopping and fighting. A swing that misses, a blocked hit or one that does no damage earns nothing
- The first level takes 4 experience, and each level roughly doubles at first, then grows by less and less, levelling off just under 500. No level ever takes more than 500 actions

| Level | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 | 13+ |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Experience to next | 4 | 8 | 16 | 30 | 57 | 103 | 170 | 254 | 337 | 403 | 446 | 471 | 485 → 500 |

- Levels never cap: past level 13 every level takes just under 500
- That puts a Netherite head (level 6) about 115 actions in, and Sharpness X on a sword (10 points, level 11) about 1,400 in
- Every level up earns **1 upgrade point** (see Upgrades). Once a tool has bought everything it wants it keeps levelling, but the extra points have nothing left to buy

### Upgrades
- **Shift + Right Click** with a tool opens its **upgrade tree**, wherever you're looking (on a block it opens the tree instead of stripping or tilling)
- Every modifier the tool can have is a **branch**, bought one level at a time with upgrade points: **Click** to buy the next level
- Each level of a branch costs the same, set by how rare vanilla makes the enchantment: **1** for common ones (Efficiency, Sharpness), **2** for uncommon ones (Unbreaking, Smite, Knockback, Beheading), **3** for rare ones (Fortune, Looting, Fire Aspect, Sweeping Edge, Leeching, Auto-Smelt) and **4** for very rare ones (Silk Touch). **Mending** costs **6**
- Modifiers that can't go together form a **fork**, joined by a bracket on the left: buying into a branch locks the ones it clashes with. Sharpness, Smite and Bane of Arthropods are one fork, and Silk Touch against Fortune and Auto-Smelt (which go together) another
- **Refunds are always in full:** **Right Click** a branch to refund its top level, or **Shift + Right Click** to refund the whole branch. Refund every point in a branch and the rest of its fork opens back up
- Hovering a branch shows its level, the next level's cost, what it's locked by, and what choosing it would lock
- Every fork bought to the max down its dearest branch is a sword's whole tree: 186 points, so level 187 and about 89,000 actions. Raise `pointsPerLevel` for a quicker climb

### Modifiers
- Modifiers are enchantments, and they only come from upgrade points: these tools can't be enchanted at an enchanting table, take enchanted books in an anvil, or go in a grindstone
- Modifiers with more than one level go past their vanilla max, up to X by default: Sharpness X, Efficiency X, Unbreaking X, Leeching X and so on. Modifiers with only one level, such as Silk Touch, Mending and Auto-Smelt, stay at I, and Beheading stops at V, where it already drops a head every time
- Modifiers clash just like vanilla: a tool never has both Sharpness and Smite, or Fortune and Silk Touch
- A tool's tree only has the modifiers that suit it (vanilla axes can take Sharpness, so these can too)

| Tools | Modifiers |
|---|---|
| Every tool | Unbreaking, Mending |
| Pickaxe, Axe, Shovel, Hoe | Efficiency, Fortune, Silk Touch, **Auto-Smelt** |
| Sword, Spear (and Axe) | Sharpness, Smite, Bane of Arthropods |
| Sword, Spear | Fire Aspect, Knockback, Looting, **Leeching** |
| Sword | Sweeping Edge |
| Spear | Lunge |
| Claymore | **Beheading** (and nothing else but Unbreaking and Mending) |

- **Auto-Smelt** (new): blocks drop what they'd smelt into, so iron ore gives iron ingots, and it works with Fortune. It can't go with Silk Touch
- **Leeching** (new): heals you for 10% of the damage you deal per level, so all of it at X
- **Beheading** (new): a mob you kill with the claymore has a 20% chance per level of dropping its head, so it always does at V. It covers every mob a charged creeper gets a head from (zombie, skeleton, wither skeleton, creeper, piglin), plus players and the Ender Dragon, and never doubles a head the mob already dropped. The heads are the `lemongritandgrind:gameplay/beheading` loot table, so datapacks can add more
- The modifiers in the upgrade tree are the `lemongritandgrind:modifiers` enchantment tag, so datapacks can add or remove them
- Every modifier changes how the tool looks, reworking a part of it in the spirit of Tinkers' Construct, and they all stack. Some reach a little past the tool's outline, so they read clearly even on thin heads:
  - **Sharpness** whitens and polishes the blade, **Smite** gilds its edge, and **Bane of Arthropods** sets a spider eye bulging out of half the crossguard (or the joint on other tools)
  - **Knockback** packs a blob of slime over the other half of the crossguard, **Looting** sets emeralds into the blade, and **Leeching** soaks the lower blade in blood
  - **Fire Aspect** sets flames along the edge, and **Auto-Smelt** makes the head glow hot from the tip
  - **Fortune** sets lapis gems all over the head, and **Silk Touch** gives it a silken sheen
  - **Efficiency** winds sparking redstone wire down the whole handle, **Sweeping Edge** wraps the sword's grip in a trailing wind, and **Lunge** adds prismarine fins to the top of the spear's shaft
  - **Unbreaking** reinforces the whole handle with thick obsidian bands, and **Mending** makes experience glow out of the end of the handle
  - **Beheading** runs blood down the claymore's edge, dripping off it

### Modifier Config
- Set by the server and synced to players (`lemongritandgrind-synced.toml`). Turning a modifier off stops tools buying it from then on; tools that already have it keep it, and can still refund it
- `pointsPerLevel` (1 to 100, default 1): the upgrade points a tool earns each level up
- `pointCosts` (default `["minecraft:mending=6"]`): what each level of a modifier costs, as `"enchantment id=cost"`. Anything not listed costs by its vanilla rarity (1, 2, 3 or 4). Changing a cost changes it for points already spent too, so a tool can end up owing points (shown in red) until something is refunded
- Modifiers that change drops each have their own switch: `autoSmelt`, `silkTouch`, `fortune`, `looting`, `beheading` and `fireAspect`
- Any other modifier can be turned off by adding its id to `disabledModifiers`, such as `"minecraft:mending"`
- `multilevelMaxLevel` (1 to 10, default 10): the highest level a modifier with more than one level can reach. A modifier whose vanilla max is already higher keeps that instead, and Beheading always stops at V

## License
Lemon Grit and Grind is licensed under the [MIT License](LICENSE.md).
