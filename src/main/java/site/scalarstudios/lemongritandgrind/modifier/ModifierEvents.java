package site.scalarstudios.lemongritandgrind.modifier;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.GrindstoneEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;
import site.scalarstudios.lemongritandgrind.item.HeadedToolItem;

/**
 * Runs the Leeching modifier, and keeps tools out of the grindstone, which would strip the modifiers they levelled up
 * for. Enchanting tables and books are refused by the tools themselves (see HeadedToolItem).
 */
@EventBusSubscriber(modid = LemonGritAndGrind.MODID)
public class ModifierEvents {
    // How much of the damage dealt each level of Leeching heals
    private static final float LEECHING_PER_LEVEL = 0.1F;

    @SubscribeEvent
    static void onLivingDamage(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)
                || event.getSource().getDirectEntity() != attacker
                || !(attacker.level() instanceof ServerLevel level)
                || event.getInflictedDamage() <= 0.0F) {
            return;
        }
        ItemStack weapon = event.getSource().getWeaponItem();
        if (weapon == null || weapon.isEmpty()) {
            return;
        }
        int leeching = Modifiers.getLevel(weapon, Modifiers.LEECHING, level);
        if (leeching > 0) {
            attacker.heal(event.getInflictedDamage() * LEECHING_PER_LEVEL * leeching);
        }
    }

    @SubscribeEvent
    static void onGrindstonePlace(GrindstoneEvent.OnPlaceItem event) {
        if (event.getTopItem().getItem() instanceof HeadedToolItem || event.getBottomItem().getItem() instanceof HeadedToolItem) {
            event.setCanceled(true);
        }
    }
}
