package site.scalarstudios.lemongritandgrind;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.lemongritandgrind.client.HasModifier;
import site.scalarstudios.lemongritandgrind.client.ToolForgeScreen;
import site.scalarstudios.lemongritandgrind.menu.LemonGritAndGrindMenuTypes;

@Mod(value = LemonGritAndGrind.MODID, dist = Dist.CLIENT)
public class LemonGritAndGrindClient {
    // The Tool Forge's screen
    private static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(LemonGritAndGrind.MODID);

    // The item model condition tools use to draw an overlay for each modifier they have
    private static final DeferredRegister<MapCodec<? extends ConditionalItemModelProperty>> CONDITIONAL_PROPERTIES =
            DeferredRegister.create(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, LemonGritAndGrind.MODID);

    static {
        MENU_SCREENS.registerScreen(LemonGritAndGrindMenuTypes.TOOL_FORGE, ToolForgeScreen::new);
        CONDITIONAL_PROPERTIES.register("has_modifier", () -> HasModifier.MAP_CODEC);
    }

    public LemonGritAndGrindClient(IEventBus modEventBus, ModContainer container) {
        MENU_SCREENS.register(modEventBus);
        CONDITIONAL_PROPERTIES.register(modEventBus);
    }
}
