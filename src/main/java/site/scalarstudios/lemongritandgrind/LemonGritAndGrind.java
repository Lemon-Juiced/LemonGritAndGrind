package site.scalarstudios.lemongritandgrind;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(LemonGritAndGrind.MODID)
public class LemonGritAndGrind {
    public static final String MODID = "lemongritandgrind";

    public LemonGritAndGrind(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {}
}
