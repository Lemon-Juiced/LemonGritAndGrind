package site.scalarstudios.lemongritandgrind.modifier;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.GrindstoneEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;
import site.scalarstudios.lemongritandgrind.item.HeadedToolItem;

/**
 * Runs the Leeching and Beheading modifiers, and keeps tools out of the grindstone, which would strip the modifiers they levelled up
 * for. Enchanting tables and books are refused by the tools themselves (see HeadedToolItem).
 */
@EventBusSubscriber(modid = LemonGritAndGrind.MODID)
public class ModifierEvents {
    // How much of the damage dealt each level of Leeching heals
    private static final float LEECHING_PER_LEVEL = 0.1F;
    // The chance each level of Beheading gives of a mob dropping its head, so V always does
    private static final float BEHEADING_PER_LEVEL = 0.2F;
    // The heads Beheading can drop: players, the Ender Dragon, and every mob a charged creeper gets a head from
    private static final ResourceKey<LootTable> BEHEADING_LOOT = ResourceKey.create(Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath(LemonGritAndGrind.MODID, "gameplay/beheading"));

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

    /**
     * A melee kill with Beheading can drop the victim's head, unless it's already dropping one, such as a wither
     * skeleton's skull
     */
    @SubscribeEvent
    static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)
                || event.getSource().getDirectEntity() != attacker
                || !(victim.level() instanceof ServerLevel level)) {
            return;
        }
        ItemStack weapon = event.getSource().getWeaponItem();
        if (weapon == null || weapon.isEmpty()) {
            return;
        }
        int beheading = Modifiers.getLevel(weapon, Modifiers.BEHEADING, level);
        if (beheading <= 0 || attacker.getRandom().nextFloat() >= beheading * BEHEADING_PER_LEVEL) {
            return;
        }
        victim.dropFromLootTable(level, event.getSource(), true, BEHEADING_LOOT, head -> {
            boolean alreadyDropped = event.getDrops().stream().anyMatch(drop -> drop.getItem().is(head.getItem()));
            if (!alreadyDropped) {
                ItemEntity drop = new ItemEntity(level, victim.getX(), victim.getY(), victim.getZ(), head);
                drop.setDefaultPickUpDelay();
                event.getDrops().add(drop);
            }
        });
    }

    @SubscribeEvent
    static void onGrindstonePlace(GrindstoneEvent.OnPlaceItem event) {
        if (event.getTopItem().getItem() instanceof HeadedToolItem || event.getBottomItem().getItem() instanceof HeadedToolItem) {
            event.setCanceled(true);
        }
    }
}
