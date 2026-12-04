package site.scalarstudios.lemongritandgrind.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jspecify.annotations.Nullable;

/**
 * An item model condition for whether a tool has a modifier, so the tool's model can draw that modifier's overlay.
 * Used in item models as {"type": "minecraft:condition", "property": "lemongritandgrind:has_modifier", "modifier": "minecraft:sharpness", ...}
 */
public record HasModifier(ResourceKey<Enchantment> modifier) implements ConditionalItemModelProperty {
    public static final MapCodec<HasModifier> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            ResourceKey.codec(Registries.ENCHANTMENT).fieldOf("modifier").forGetter(HasModifier::modifier)
    ).apply(i, HasModifier::new));

    @Override
    public boolean get(ItemStack itemStack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
        for (Holder<Enchantment> enchantment : itemStack.getEnchantments().keySet()) {
            if (enchantment.is(this.modifier)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public MapCodec<HasModifier> type() {
        return MAP_CODEC;
    }
}
