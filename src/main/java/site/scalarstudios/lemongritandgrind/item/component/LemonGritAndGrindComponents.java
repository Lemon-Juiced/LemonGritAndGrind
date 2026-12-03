package site.scalarstudios.lemongritandgrind.item.component;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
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

    public static void register(IEventBus eventBus) {
        COMPONENTS.register(eventBus);
    }
}
