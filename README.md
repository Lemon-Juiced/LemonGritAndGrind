# Lemon Grit and Grind
***Tools that grow with you: earn experience, level up and pick up modifiers, for Minecraft 26.3+***

## Requirements
- [NeoForge](https://neoforged.net/) for Minecraft 26.3+

## Overview
- Tools earn **experience** as you use them and **level up** over time
- Each level up rolls a random **modifier** that is applied to the tool automatically
- A tool's **head** decides what it can mine, and is upgraded separately from its level
- Better heads are unlocked by levelling the tool, so a tool has to prove itself before it can be upgraded
- Modifiers that change what blocks and mobs drop can be turned off in the config

## Features
### Tools
- Pickaxe, Axe, Shovel, Hoe, Sword and Spear, crafted like vanilla tools with **Flint** and sticks
- Each tool with each head behaves exactly like the vanilla tool of that tier, spear charging included
- Every tool starts with a Flint head and is upgraded from there, rather than crafting a new tool for each tier
- The tooltip shows the tool's head, level, experience, and the next head it can take

### Tool Heads
- Every tool has a head that decides its mining tier, speed, **durability**, damage and repair material
- Every tool has its own heads (Copper Pickaxe Head, Copper Axe Head and so on), and each head only fits its own tool
- Heads are crafted with a **Pattern** for that tool and as much metal as the vanilla tool's head (pickaxe and axe 3, hoe and sword 2, shovel and spear 1). The pattern is given back, so each one only needs making once
- Patterns are crafted in the tool's own shape, with paper in place of the head
- Put a tool and its next head in a **Tool Forge** to swap the head. The Tool Forge is crafted like a Smithing Table with flint in place of iron, so it's available from the start (the Smithing Table needs iron, which comes after Copper heads)
- A head can only be swapped for the next one up the ladder, and only once the tool has reached the head's level: one level per head
- Changing a head never resets the tool's level, experience, enchantments or modifiers, and the new head comes undamaged
- The tool's texture and name change to match its head

| Level | Head | Made from | Mines like | Durability |
|---|---|---|---|---|
| 1 | **Flint** | The head every tool is crafted with | Wood | 100 |
| 2 | **Copper** | Copper Ingots | Copper (adds iron, tin, copper and lapis ores) | 190 |
| 3 | **Bronze** | Bronze Ingots | Copper, plus manganese ore | 225 |
| 4 | **Iron** | Iron Ingots | Iron | 250 |
| 5 | **Steel** | Steel Ingots | Diamond, taking its place | 1561 |
| 6 | **Netherite** | The Steel head for that tool and a Netherite Ingot, no pattern needed | Netherite | 2031 |

- Each head's mining tier is a block tag (`lemongritandgrind:incorrect_for_<head>_tool`) that datapacks can change

### Style
- Everything in the mod uses the vanilla style: tools, heads, ingots, raw ores, ores and storage blocks are vanilla textures recolored for each material, heads are the vanilla tool without its stick, patterns are a blank map with the head traced on it, the Tool Forge is the Smithing Table in flint and oak, and alloys are vanilla ingots stacked

### Materials
- **Tin Ore** generates in the overworld alongside copper, in stone and deepslate, and needs a Copper head or better to mine
- **Manganese Ore**, a slightly pink metal, generates a little rarer and deeper, and needs a Bronze head or better to mine (vanilla tools need stone)
- Smelt the raw ores into **Tin Ingots** and **Manganese Ingots**; the raw ores and ingots all have storage blocks
- Both alloys are made the same way: craft 3 of the base metal with 1 of the other into 4 **Alloy**, which looks like the ingots stacked together, then cook it in a **Blast Furnace** into ingots
  - **Bronze Alloy:** 3 copper ingots and 1 tin ingot
  - **Steel Alloy:** 3 iron ingots and 1 manganese ingot
- Alloys take any item in the `c:ingots/...` tags, so other mods' tin and manganese work too

### Config
- `tinEnabled` and `manganeseEnabled` (startup config): turn this mod's tin or manganese off, for example when another mod already adds it. The ore stops generating in new chunks and its items leave the creative tab

### Levelling
- Tools earn experience from the work they're made for: mining for pickaxes, chopping for axes, fighting for swords and spears
- Each level takes more experience than the last
- Every level up applies one random modifier to the tool
- For now a tool earns 1 experience per block it's made for, or per hit for swords and spears, and each level takes 50 more experience than the last

### Modifiers
- Modifiers are rolled at random from the ones that suit the tool
- Modifiers that affect drops can be switched off one by one in the config, so they never roll:
  - **Tools:** Auto-Smelt, Silk Touch and Fortune
  - **Weapons:** Looting and Fire Aspect
- A tool's texture changes as it picks up modifiers, with each modifier adding its own detail on top of the head

## Planned
- The full list of modifiers and what each one does
- How much experience each level takes, and how much each action is worth (including tilling with a hoe and fighting with other tools)
- The texture detail each modifier adds to a tool
- A custom tier beyond Netherite

## License
Lemon Grit and Grind is licensed under the [MIT License](LICENSE.md).
