package site.scalarstudios.lemongritandgrind;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import site.scalarstudios.lemongritandgrind.block.LemonGritAndGrindBlocks;
import site.scalarstudios.lemongritandgrind.compat.LiteminerCompat;
import site.scalarstudios.lemongritandgrind.config.LemonGritAndGrindConditions;
import site.scalarstudios.lemongritandgrind.config.LemonGritAndGrindConfig;
import site.scalarstudios.lemongritandgrind.item.LemonGritAndGrindCreativeTabs;
import site.scalarstudios.lemongritandgrind.item.LemonGritAndGrindItems;
import site.scalarstudios.lemongritandgrind.item.component.LemonGritAndGrindComponents;
import site.scalarstudios.lemongritandgrind.modifier.LemonGritAndGrindLootModifiers;
import site.scalarstudios.lemongritandgrind.modifier.ModifierConfig;
import site.scalarstudios.lemongritandgrind.network.UpgradePayload;
import site.scalarstudios.lemongritandgrind.recipe.LemonGritAndGrindRecipes;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(LemonGritAndGrind.MODID)
public class LemonGritAndGrind {
    public static final String MODID = "lemongritandgrind";

    public LemonGritAndGrind(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerPayloads);

        // Startup config, read before datapacks load so it can turn ore generation off
        modContainer.registerConfig(ModConfig.Type.STARTUP, LemonGritAndGrindConfig.SPEC);

        // Config for upgrade points and which modifiers tools can buy, set by the server and synced to players
        modContainer.registerConfig(ModConfig.Type.SYNCED, ModifierConfig.SPEC);

        // Register Data Components, Blocks, Items, Recipes, Conditions and Loot Modifiers
        LemonGritAndGrindComponents.register(modEventBus);
        LemonGritAndGrindBlocks.register(modEventBus);
        LemonGritAndGrindItems.register(modEventBus);
        LemonGritAndGrindRecipes.register(modEventBus);
        LemonGritAndGrindConditions.register(modEventBus);
        LemonGritAndGrindLootModifiers.register(modEventBus);

        // Register Creative Tabs
        LemonGritAndGrindCreativeTabs.register(modEventBus);
        modEventBus.addListener(LemonGritAndGrindCreativeTabs::registerTabs);

        // Optional compat, only touched when the other mod is installed
        if (ModList.get().isLoaded(LiteminerCompat.MODID)) {
            LiteminerCompat.init();
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {}

    /**
     * Registers the packet the upgrade screen sends to buy and refund upgrades
     */
    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(UpgradePayload.TYPE, UpgradePayload.STREAM_CODEC, UpgradePayload::handle);
    }
}
