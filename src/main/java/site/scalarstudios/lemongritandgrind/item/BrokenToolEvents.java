package site.scalarstudios.lemongritandgrind.item;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;

/**
 * A broken tool hits like a fist: its attack damage and speed come from its attribute modifiers, which are taken away
 * while it's broken. The rest of what a broken tool can't do is in HeadedToolItem.
 */
@EventBusSubscriber(modid = LemonGritAndGrind.MODID)
public class BrokenToolEvents {
    @SubscribeEvent
    static void onItemAttributeModifiers(ItemAttributeModifierEvent event) {
        if (event.getItemStack().getItem() instanceof HeadedToolItem && HeadedToolItem.isBroken(event.getItemStack())) {
            event.clearModifiers();
        }
    }
}
