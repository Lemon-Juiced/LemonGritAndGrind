package site.scalarstudios.lemongritandgrind.modifier;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrindTags;
import site.scalarstudios.lemongritandgrind.item.component.LemonGritAndGrindComponents;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Modifiers are enchantments that tools gain by levelling up instead of at an enchanting table. Each level up rolls one
 * from the lemongritandgrind:modifiers enchantment tag: either a new modifier at level I, or one more level of a modifier
 * the tool already has, up to its max level. A modifier with more than one level can go past its vanilla max, up to the
 * level set in ModifierConfig, so a tool can reach Sharpness VI or Efficiency X. Rolls are weighted by each
 * enchantment's vanilla weight, so Mending is rare and Efficiency is common, and a new modifier must be compatible with
 * the ones the tool has, so a tool never gets both Sharpness and Smite, or Fortune and Silk Touch.
 *
 * At the Tool Forge the player can switch a modifier off. It moves to the tool's switched_off_modifiers component,
 * keeping its level: it does nothing there, never rolls again, and no longer blocks the modifiers it clashes with. It
 * can be switched back on as long as it doesn't clash with anything the tool has gained since.
 */
public class Modifiers {
    // The mod's own modifiers, defined as enchantments in data/lemongritandgrind/enchantment
    public static final ResourceKey<Enchantment> LEECHING = key("leeching");
    public static final ResourceKey<Enchantment> AUTO_SMELT = key("auto_smelt");
    public static final ResourceKey<Enchantment> BEHEADING = key("beheading");

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(LemonGritAndGrind.MODID, name));
    }

    /**
     * A modifier a tool gained, and the level it now has
     */
    public record Gained(Holder<Enchantment> modifier, int level) {
    }

    /**
     * One of a tool's modifiers, as listed at the Tool Forge
     *
     * @param modifier the modifier's enchantment
     * @param level its level
     * @param on whether it's switched on
     */
    public record Entry(Holder<Enchantment> modifier, int level, boolean on) {
    }

    /**
     * Rolls one modifier onto a tool and applies it
     *
     * @param tool the tool that levelled up
     * @param level the level it's in, for the enchantment registry
     * @param random the random source to roll with
     * @return the modifier gained, or null if the tool can't gain any more
     */
    public static @Nullable Gained roll(ItemStack tool, ServerLevel level, RandomSource random) {
        List<Holder<Enchantment>> candidates = candidates(tool, level);
        int totalWeight = candidates.stream().mapToInt(modifier -> modifier.value().getWeight()).sum();
        if (candidates.isEmpty() || totalWeight <= 0) {
            return null;
        }
        ItemEnchantments current = tool.getEnchantments();

        int pick = random.nextInt(totalWeight);
        for (Holder<Enchantment> modifier : candidates) {
            pick -= modifier.value().getWeight();
            if (pick < 0) {
                int newLevel = current.getLevel(modifier) + 1;
                tool.enchant(modifier, newLevel);
                return new Gained(modifier, newLevel);
            }
        }
        return null;
    }

    /**
     * @param tool the tool
     * @param level the level it's in, for the enchantment registry
     * @return whether the tool can still gain a modifier, either a new one or another level of one it has
     */
    public static boolean canGain(ItemStack tool, ServerLevel level) {
        return !candidates(tool, level).isEmpty();
    }

    /**
     * @return every modifier the tool could gain on its next level up
     */
    private static List<Holder<Enchantment>> candidates(ItemStack tool, ServerLevel level) {
        Registry<Enchantment> registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        ItemEnchantments current = tool.getEnchantments();
        ItemEnchantments switchedOff = switchedOff(tool);
        List<Holder<Enchantment>> candidates = new ArrayList<>();
        for (Holder<Enchantment> modifier : registry.getTagOrEmpty(LemonGritAndGrindTags.Enchantments.MODIFIERS)) {
            Enchantment enchantment = modifier.value();
            // Checks the enchantment's item tag directly: the tools themselves refuse every enchantment, so books and
            // enchanting tables can't add any
            // A switched off modifier stays off: it never rolls again, as new or as an upgrade
            if (!ModifierConfig.isAllowed(modifier) || !enchantment.isSupportedItem(tool) || enchantment.getWeight() <= 0
                    || switchedOff.getLevel(modifier) > 0) {
                continue;
            }
            int currentLevel = current.getLevel(modifier);
            boolean canGain = currentLevel > 0
                    ? currentLevel < ModifierConfig.maxLevel(modifier)
                    : EnchantmentHelper.isEnchantmentCompatible(current.keySet(), modifier);
            if (canGain) {
                candidates.add(modifier);
            }
        }
        return candidates;
    }

    /**
     * @param tool the tool
     * @return the modifiers the player has switched off on it
     */
    public static ItemEnchantments switchedOff(ItemStack tool) {
        return tool.getOrDefault(LemonGritAndGrindComponents.SWITCHED_OFF_MODIFIERS.get(), ItemEnchantments.EMPTY);
    }

    /**
     * Lists every modifier on a tool, on or off, in a fixed order (by id) so the client and server agree on which is
     * which
     *
     * @param tool the tool
     * @return its modifiers
     */
    public static List<Entry> entries(ItemStack tool) {
        List<Entry> entries = new ArrayList<>();
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : tool.getEnchantments().entrySet()) {
            entries.add(new Entry(entry.getKey(), entry.getIntValue(), true));
        }
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : switchedOff(tool).entrySet()) {
            entries.add(new Entry(entry.getKey(), entry.getIntValue(), false));
        }
        entries.sort(Comparator.comparing(entry -> entry.modifier().unwrapKey().map(key -> key.identifier().toString()).orElse("")));
        return entries;
    }

    /**
     * @param tool the tool
     * @param modifier a modifier that's switched off on it
     * @return a switched on modifier that keeps it from coming back on, or null if it can
     */
    public static @Nullable Holder<Enchantment> clash(ItemStack tool, Holder<Enchantment> modifier) {
        for (Holder<Enchantment> on : tool.getEnchantments().keySet()) {
            if (!on.equals(modifier) && !Enchantment.areCompatible(on, modifier)) {
                return on;
            }
        }
        return null;
    }

    /**
     * @param tool the tool
     * @param modifier one of its modifiers
     * @param registries the registries, for the modifier tag
     * @return the other modifiers this tool could have that clash with it, so can't roll or come back on while it's on
     */
    public static List<Holder<Enchantment>> blocks(ItemStack tool, Holder<Enchantment> modifier, RegistryAccess registries) {
        List<Holder<Enchantment>> blocked = new ArrayList<>();
        for (Holder<Enchantment> other : registries.lookupOrThrow(Registries.ENCHANTMENT).getTagOrEmpty(LemonGritAndGrindTags.Enchantments.MODIFIERS)) {
            if (!other.equals(modifier) && other.value().isSupportedItem(tool) && !Enchantment.areCompatible(modifier, other)) {
                blocked.add(other);
            }
        }
        return blocked;
    }

    /**
     * Switches one of a tool's modifiers on or off
     *
     * @param tool the tool, changed in place
     * @param index the modifier's place in entries()
     * @return whether anything changed: a modifier can't come back on while it clashes with another
     */
    public static boolean toggle(ItemStack tool, int index) {
        List<Entry> entries = entries(tool);
        if (index < 0 || index >= entries.size()) {
            return false;
        }
        Entry entry = entries.get(index);
        Holder<Enchantment> modifier = entry.modifier();
        if (entry.on()) {
            EnchantmentHelper.updateEnchantments(tool, enchantments -> enchantments.removeIf(modifier::equals));
            ItemEnchantments.Mutable off = new ItemEnchantments.Mutable(switchedOff(tool));
            off.set(modifier, entry.level());
            tool.set(LemonGritAndGrindComponents.SWITCHED_OFF_MODIFIERS.get(), off.toImmutable());
        } else {
            if (clash(tool, modifier) != null) {
                return false;
            }
            ItemEnchantments.Mutable off = new ItemEnchantments.Mutable(switchedOff(tool));
            off.removeIf(modifier::equals);
            if (off.keySet().isEmpty()) {
                tool.remove(LemonGritAndGrindComponents.SWITCHED_OFF_MODIFIERS.get());
            } else {
                tool.set(LemonGritAndGrindComponents.SWITCHED_OFF_MODIFIERS.get(), off.toImmutable());
            }
            tool.enchant(modifier, entry.level());
        }
        return true;
    }

    /**
     * @param tool the tool
     * @param modifier one of the mod's own modifiers
     * @param level the level, for the enchantment registry
     * @return the tool's working level of that modifier, or 0 if it doesn't have it or the tool is broken
     */
    public static int getLevel(ItemStack tool, ResourceKey<Enchantment> modifier, ServerLevel level) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(modifier)
                .map(tool::getEnchantmentLevel)
                .orElse(0);
    }
}
