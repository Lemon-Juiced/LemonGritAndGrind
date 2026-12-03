package site.scalarstudios.lemongritandgrind;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import site.scalarstudios.lemongritandgrind.client.ToolForgeScreen;
import site.scalarstudios.lemongritandgrind.menu.LemonGritAndGrindMenuTypes;

@Mod(value = LemonGritAndGrind.MODID, dist = Dist.CLIENT)

@EventBusSubscriber(modid = LemonGritAndGrind.MODID, value = Dist.CLIENT)
public class LemonGritAndGrindClient {
    public LemonGritAndGrindClient(ModContainer container) {}

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {}

    /**
     * Registers the Tool Forge's screen
     *
     * @param event the event to register menu screens with
     */
    @SubscribeEvent
    static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(LemonGritAndGrindMenuTypes.TOOL_FORGE.get(), ToolForgeScreen::new);
    }
}
