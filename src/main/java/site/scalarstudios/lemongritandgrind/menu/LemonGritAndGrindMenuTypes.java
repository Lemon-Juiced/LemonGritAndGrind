package site.scalarstudios.lemongritandgrind.menu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;

public class LemonGritAndGrindMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, LemonGritAndGrind.MODID);

    // Tool Forge
    public static final DeferredHolder<MenuType<?>, MenuType<ToolForgeMenu>> TOOL_FORGE = MENU_TYPES.register("tool_forge",
            () -> IMenuTypeExtension.create((containerId, inventory, extraData) -> new ToolForgeMenu(containerId, inventory)));

    public static void register(IEventBus eventBus) {
        MENU_TYPES.register(eventBus);
    }
}
