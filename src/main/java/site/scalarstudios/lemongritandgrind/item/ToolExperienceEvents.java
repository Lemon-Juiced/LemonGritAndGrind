package site.scalarstudios.lemongritandgrind.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;

/**
 * Swords, spears, claymores and axes earn 1 experience for every hit that actually hurts a mob, swings and spear stabs alike. A swing that
 * misses, a hit that's blocked or does no damage, or one on a mob that can't be hurt right now earns nothing, and so does
 * any hit with a broken tool.
 */
@EventBusSubscriber(modid = LemonGritAndGrind.MODID)
public class ToolExperienceEvents {
    @SubscribeEvent
    static void onLivingDamage(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)
                || event.getSource().getDirectEntity() != attacker
                || event.getInflictedDamage() <= 0.0F) {
            return;
        }
        ItemStack weapon = event.getSource().getWeaponItem();
        if (weapon != null && weapon.getItem() instanceof HeadedToolItem tool && tool.getType().earnsFromHits()
                && !HeadedToolItem.isBroken(weapon)) {
            HeadedToolItem.addExperience(weapon, attacker, 1);
        }
    }
}
