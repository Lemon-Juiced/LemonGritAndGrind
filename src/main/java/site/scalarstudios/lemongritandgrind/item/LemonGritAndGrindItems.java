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
    // moves up a head at a time at the Tool Forge
    public static final Map<ToolType, Map<ToolHead, DeferredItem<HeadedToolItem>>> TOOLS = registerTools();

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

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
