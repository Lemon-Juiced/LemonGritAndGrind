package site.scalarstudios.lemongritandgrind;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@Mod(value = LemonGritAndGrind.MODID, dist = Dist.CLIENT)

@EventBusSubscriber(modid = LemonGritAndGrind.MODID, value = Dist.CLIENT)
public class LemonGritAndGrindClient {
    public LemonGritAndGrindClient(ModContainer container) {}

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {}
}
