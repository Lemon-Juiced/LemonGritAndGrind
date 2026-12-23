package site.scalarstudios.lemongritandgrind.item.component;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;

public class LemonGritAndGrindComponents {
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, LemonGritAndGrind.MODID);

    // A tool's level and experience, synced to clients for the tooltip
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ToolProgress>> TOOL_PROGRESS = COMPONENTS.registerComponentType(
            "tool_progress",
            builder -> builder.persistent(ToolProgress.CODEC).networkSynchronized(ToolProgress.STREAM_CODEC)
    );

    // Modifiers switched off at the Tool Forge, from before the upgrade tree. Only kept so those tools still load: a
    // tool drops it the first time it's in an inventory (see HeadedToolItem.inventoryTick)
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemEnchantments>> SWITCHED_OFF_MODIFIERS = COMPONENTS.registerComponentType(
            "switched_off_modifiers",
            builder -> builder.persistent(ItemEnchantments.CODEC).networkSynchronized(ItemEnchantments.STREAM_CODEC)
    );

    public static void register(IEventBus eventBus) {
        COMPONENTS.register(eventBus);
    }
}
