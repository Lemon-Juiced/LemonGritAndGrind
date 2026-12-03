package site.scalarstudios.lemongritandgrind.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;
import site.scalarstudios.lemongritandgrind.block.LemonGritAndGrindBlocks;
import site.scalarstudios.lemongritandgrind.config.LemonGritAndGrindConfig;
import site.scalarstudios.lemongritandgrind.tool.ToolHead;
import site.scalarstudios.lemongritandgrind.tool.ToolType;

import java.util.Map;

public class LemonGritAndGrindCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LemonGritAndGrind.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> LEMON_GRIT_AND_GRIND_TAB = CREATIVE_MODE_TABS.register("lemon_grit_and_grind", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.lemongritandgrind"))
            .icon(() -> new ItemStack(LemonGritAndGrindItems.tool(ToolType.PICKAXE, ToolHead.COPPER).get()))
            .build());

    public static void registerTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == LEMON_GRIT_AND_GRIND_TAB.get()) {
            event.accept(LemonGritAndGrindBlocks.TOOL_FORGE.get());
            for (ToolType type : ToolType.values()) {
                event.accept(LemonGritAndGrindItems.TOOL_PATTERNS.get(type).get());
            }
            // Every tool with every head, so the heads can be tried without levelling a tool first
            for (Map<ToolHead, DeferredItem<HeadedToolItem>> tools : LemonGritAndGrindItems.TOOLS.values()) {
                for (DeferredItem<HeadedToolItem> tool : tools.values()) {
                    event.accept(tool.get());
                }
            }
            for (Map<ToolHead, DeferredItem<ToolHeadItem>> heads : LemonGritAndGrindItems.TOOL_HEADS.values()) {
                for (DeferredItem<ToolHeadItem> head : heads.values()) {
                    event.accept(head.get());
                }
            }
            if (LemonGritAndGrindConfig.TIN_ENABLED.getAsBoolean()) {
                event.accept(LemonGritAndGrindBlocks.TIN_ORE.get());
                event.accept(LemonGritAndGrindBlocks.DEEPSLATE_TIN_ORE.get());
                event.accept(LemonGritAndGrindBlocks.RAW_TIN_BLOCK.get());
                event.accept(LemonGritAndGrindBlocks.TIN_BLOCK.get());
                event.accept(LemonGritAndGrindItems.RAW_TIN.get());
                event.accept(LemonGritAndGrindItems.TIN_INGOT.get());
            }
            if (LemonGritAndGrindConfig.MANGANESE_ENABLED.getAsBoolean()) {
                event.accept(LemonGritAndGrindBlocks.MANGANESE_ORE.get());
                event.accept(LemonGritAndGrindBlocks.DEEPSLATE_MANGANESE_ORE.get());
                event.accept(LemonGritAndGrindBlocks.RAW_MANGANESE_BLOCK.get());
                event.accept(LemonGritAndGrindBlocks.MANGANESE_BLOCK.get());
                event.accept(LemonGritAndGrindItems.RAW_MANGANESE.get());
                event.accept(LemonGritAndGrindItems.MANGANESE_INGOT.get());
            }
            event.accept(LemonGritAndGrindItems.BRONZE_ALLOY.get());
            event.accept(LemonGritAndGrindItems.BRONZE_INGOT.get());
            event.accept(LemonGritAndGrindItems.STEEL_ALLOY.get());
            event.accept(LemonGritAndGrindItems.STEEL_INGOT.get());
        }
    }

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
