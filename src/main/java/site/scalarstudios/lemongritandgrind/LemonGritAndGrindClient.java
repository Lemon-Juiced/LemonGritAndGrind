package site.scalarstudios.lemongritandgrind;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.lemongritandgrind.client.HasModifier;
import site.scalarstudios.lemongritandgrind.client.UpgradeScreen;
import site.scalarstudios.lemongritandgrind.item.HeadedToolItem;

@Mod(value = LemonGritAndGrind.MODID, dist = Dist.CLIENT)
public class LemonGritAndGrindClient {
    // The item model condition tools use to draw an overlay for each modifier they have
    private static final DeferredRegister<MapCodec<? extends ConditionalItemModelProperty>> CONDITIONAL_PROPERTIES =
            DeferredRegister.create(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, LemonGritAndGrind.MODID);

    static {
        CONDITIONAL_PROPERTIES.register("has_modifier", () -> HasModifier.MAP_CODEC);
    }

    public LemonGritAndGrindClient(IEventBus modEventBus, ModContainer container) {
        CONDITIONAL_PROPERTIES.register(modEventBus);

        // Shift + Right Click with a tool opens its upgrade tree
        HeadedToolItem.setUpgradeScreenOpener((player, hand) -> {
            if (player == Minecraft.getInstance().player) {
                Minecraft.getInstance().gui.setScreen(new UpgradeScreen(hand));
            }
        });
    }
}
