package site.scalarstudios.lemongritandgrind.item;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;

public class LemonGritAndGrindItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LemonGritAndGrind.MODID);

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

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
