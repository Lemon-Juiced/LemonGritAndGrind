package site.scalarstudios.lemongritandgrind.item;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;
import site.scalarstudios.lemongritandgrind.tool.ToolHead;
import site.scalarstudios.lemongritandgrind.tool.ToolType;

import java.util.EnumMap;
import java.util.Map;

public class LemonGritAndGrindItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LemonGritAndGrind.MODID);

    // Tools, one item per tool type and head (such as copper_pickaxe). Every tool is crafted with a Flint head and
    // moves up a head at a time at the Smithing Table
    public static final Map<ToolType, Map<ToolHead, DeferredItem<HeadedToolItem>>> TOOLS = registerTools();

    // Tool Heads, one for each tool and each step up from Flint (such as copper_pickaxe_head), each fitting only its own tool
    public static final Map<ToolType, Map<ToolHead, DeferredItem<ToolHeadItem>>> TOOL_HEADS = registerToolHeads();

    // Tool Patterns, one for each tool, used to craft its heads and given back each time
    public static final Map<ToolType, DeferredItem<ToolPatternItem>> TOOL_PATTERNS = registerToolPatterns();

    // Tin, smelted from Tin Ore and alloyed with copper into bronze
    public static final DeferredItem<Item> RAW_TIN = ITEMS.registerSimpleItem("raw_tin");
    public static final DeferredItem<Item> TIN_INGOT = ITEMS.registerSimpleItem("tin_ingot");

    // Manganese, smelted from Manganese Ore and alloyed with iron into steel
    public static final DeferredItem<Item> RAW_MANGANESE = ITEMS.registerSimpleItem("raw_manganese");
    public static final DeferredItem<Item> MANGANESE_INGOT = ITEMS.registerSimpleItem("manganese_ingot");

    // Alloys for the Bronze and Steel heads, crafted from their metals and then blasted into ingots
    public static final DeferredItem<Item> BRONZE_ALLOY = ITEMS.registerSimpleItem("bronze_alloy");
    public static final DeferredItem<Item> BRONZE_INGOT = ITEMS.registerSimpleItem("bronze_ingot");
    public static final DeferredItem<Item> STEEL_ALLOY = ITEMS.registerSimpleItem("steel_alloy");
    public static final DeferredItem<Item> STEEL_INGOT = ITEMS.registerSimpleItem("steel_ingot");

    /**
     * @return the tool item for a tool type and head
     */
    public static DeferredItem<HeadedToolItem> tool(ToolType type, ToolHead head) {
        return TOOLS.get(type).get(head);
    }

    private static Map<ToolType, Map<ToolHead, DeferredItem<HeadedToolItem>>> registerTools() {
        Map<ToolType, Map<ToolHead, DeferredItem<HeadedToolItem>>> tools = new EnumMap<>(ToolType.class);
        for (ToolType type : ToolType.values()) {
            Map<ToolHead, DeferredItem<HeadedToolItem>> byHead = new EnumMap<>(ToolHead.class);
            for (ToolHead head : ToolHead.values()) {
                byHead.put(head, ITEMS.registerItem(head.getName() + "_" + type.getName(),
                        properties -> new HeadedToolItem(type, head, properties),
                        () -> type.applyProperties(new Item.Properties(), head)));
            }
            tools.put(type, byHead);
        }
        return tools;
    }

    private static Map<ToolType, Map<ToolHead, DeferredItem<ToolHeadItem>>> registerToolHeads() {
        Map<ToolType, Map<ToolHead, DeferredItem<ToolHeadItem>>> heads = new EnumMap<>(ToolType.class);
        for (ToolType type : ToolType.values()) {
            Map<ToolHead, DeferredItem<ToolHeadItem>> byHead = new EnumMap<>(ToolHead.class);
            for (ToolHead head : ToolHead.values()) {
                if (head == ToolHead.FLINT) {
                    continue;
                }
                byHead.put(head, ITEMS.registerItem(head.getName() + "_" + type.getName() + "_head",
                        properties -> new ToolHeadItem(type, head, properties),
                        () -> head == ToolHead.NETHERITE ? new Item.Properties().fireResistant() : new Item.Properties()));
            }
            heads.put(type, byHead);
        }
        return heads;
    }

    private static Map<ToolType, DeferredItem<ToolPatternItem>> registerToolPatterns() {
        Map<ToolType, DeferredItem<ToolPatternItem>> patterns = new EnumMap<>(ToolType.class);
        for (ToolType type : ToolType.values()) {
            patterns.put(type, ITEMS.registerItem(type.getName() + "_pattern", properties -> new ToolPatternItem(type, properties)));
        }
        return patterns;
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
