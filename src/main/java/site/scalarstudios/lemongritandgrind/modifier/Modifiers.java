package site.scalarstudios.lemongritandgrind.modifier;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrindTags;
import site.scalarstudios.lemongritandgrind.item.HeadedToolItem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Modifiers are enchantments that tools buy with upgrade points instead of getting them at an enchanting table. A tool
 * earns points by levelling up (see ModifierConfig.POINTS_PER_LEVEL), and its level has no cap, so it keeps earning
 * them; once every branch it wants is bought, the extra points just sit there.
 *
 * The modifiers a tool can buy are the ones in the lemongritandgrind:modifiers enchantment tag that support it. Each
 * one is a branch of the upgrade tree, bought one level at a time from I up to its max level (which for multi-level
 * modifiers can go past vanilla's, see ModifierConfig.maxLevel). Every level of a branch costs the same, set per
 * modifier in ModifierConfig.pointCost, so Mending costs more than Efficiency.
 *
 * Modifiers that vanilla says can't go together (Sharpness, Smite and Bane of Arthropods, or Fortune and Silk Touch)
 * form a fork in the tree: buying into one branch locks the others until every point in it is refunded. Refunds are
 * always in full, so a player can move points around freely.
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
     * One branch of a tool's upgrade tree
     *
     * @param modifier the modifier's enchantment
     * @param level the level the tool has bought, 0 if none
     * @param maxLevel the highest level it can be bought to
     * @param cost the points each level costs
     * @param lockedBy a branch the tool has bought into that locks this one, or null if it's open
     */
    public record Branch(Holder<Enchantment> modifier, int level, int maxLevel, int cost, @Nullable Holder<Enchantment> lockedBy) {
        public boolean isMaxed() {
            return this.level >= this.maxLevel;
        }
    }

    /**
     * @param tool the tool
     * @return the points the tool has earned from its levels, spent or not
     */
    public static int earnedPoints(ItemStack tool) {
        return (HeadedToolItem.getProgress(tool).level() - 1) * ModifierConfig.POINTS_PER_LEVEL.getAsInt();
    }

    /**
     * @param tool the tool
     * @param registries the registries, for the modifier tag
     * @return the points spent on the tool's branches, at today's costs
     */
    public static int spentPoints(ItemStack tool, HolderLookup.Provider registries) {
        int spent = 0;
        for (Holder<Enchantment> modifier : allModifiers(registries)) {
            spent += tool.getEnchantments().getLevel(modifier) * ModifierConfig.pointCost(modifier);
        }
        return spent;
    }

    /**
     * @param tool the tool
     * @param registries the registries, for the modifier tag
     * @return the points the tool has left to spend. Negative if the costs went up in the config after they were spent,
     * or for a tool from before the upgrade tree, until enough is refunded
     */
    public static int availablePoints(ItemStack tool, HolderLookup.Provider registries) {
        return earnedPoints(tool) - spentPoints(tool, registries);
    }

    private static List<Holder<Enchantment>> allModifiers(HolderLookup.Provider registries) {
        return registries.lookupOrThrow(Registries.ENCHANTMENT).get(LemonGritAndGrindTags.Enchantments.MODIFIERS)
                .map(set -> set.stream().toList())
                .orElse(List.of());
    }

    /**
     * Lists a tool's upgrade tree, one list per fork, each sorted by id so the client and server agree on the order. A
     * modifier that doesn't clash with anything is a fork of its own. A branch the config turns off is left out, unless
     * the tool already bought into it, so it can still be refunded.
     *
     * @param tool the tool
     * @param registries the registries, for the modifier tag
     * @return the tool's branches, grouped into forks
     */
    public static List<List<Branch>> tree(ItemStack tool, HolderLookup.Provider registries) {
        ItemEnchantments current = tool.getEnchantments();
        List<Holder<Enchantment>> modifiers = new ArrayList<>();
        for (Holder<Enchantment> modifier : allModifiers(registries)) {
            // Checks the enchantment's item tag directly: the tools themselves refuse every enchantment, so books and
            // enchanting tables can't add any
            boolean owned = current.getLevel(modifier) > 0;
            if (modifier.value().isSupportedItem(tool) && (owned || ModifierConfig.isAllowed(modifier))) {
                modifiers.add(modifier);
            }
        }
        modifiers.sort(Comparator.comparing(Modifiers::id));

        // Each fork is everything that clashes with something else in it
        List<List<Holder<Enchantment>>> forks = new ArrayList<>();
        for (Holder<Enchantment> modifier : modifiers) {
            List<List<Holder<Enchantment>>> joined = forks.stream()
                    .filter(fork -> fork.stream().anyMatch(other -> !Enchantment.areCompatible(modifier, other)))
                    .toList();
            List<Holder<Enchantment>> merged = new ArrayList<>();
            joined.forEach(merged::addAll);
            merged.add(modifier);
            merged.sort(Comparator.comparing(Modifiers::id));
            forks.removeAll(joined);
            forks.add(merged);
        }
        forks.sort(Comparator.comparing(fork -> id(fork.getFirst())));

        List<List<Branch>> tree = new ArrayList<>();
        for (List<Holder<Enchantment>> fork : forks) {
            tree.add(fork.stream().map(modifier -> new Branch(modifier, current.getLevel(modifier), ModifierConfig.maxLevel(modifier),
                    ModifierConfig.pointCost(modifier), lockedBy(tool, modifier))).toList());
        }
        return tree;
    }

    /**
     * @return the branch the tool has bought into that locks this modifier, or null if none does
     */
    private static @Nullable Holder<Enchantment> lockedBy(ItemStack tool, Holder<Enchantment> modifier) {
        for (Holder<Enchantment> owned : tool.getEnchantments().keySet()) {
            if (!owned.equals(modifier) && !Enchantment.areCompatible(owned, modifier)) {
                return owned;
            }
        }
        return null;
    }

    /**
     * @param tool the tool
     * @param modifier the modifier's id
     * @param registries the registries, for the modifier tag
     * @return the modifier's branch on the tool, if the tool has one for it
     */
    public static Optional<Branch> branch(ItemStack tool, ResourceKey<Enchantment> modifier, HolderLookup.Provider registries) {
        return tree(tool, registries).stream()
                .flatMap(List::stream)
                .filter(branch -> branch.modifier().is(modifier))
                .findFirst();
    }

    /**
     * @return whether the tool can afford the next level of a branch, and nothing locks it
     */
    public static boolean canBuy(ItemStack tool, Branch branch, HolderLookup.Provider registries) {
        return branch.lockedBy() == null && !branch.isMaxed() && ModifierConfig.isAllowed(branch.modifier())
                && availablePoints(tool, registries) >= branch.cost();
    }

    /**
     * Buys the next level of one of a tool's branches
     *
     * @param tool the tool, changed in place
     * @param modifier the branch's modifier
     * @param registries the registries, for the modifier tag
     * @return whether it was bought
     */
    public static boolean buy(ItemStack tool, ResourceKey<Enchantment> modifier, HolderLookup.Provider registries) {
        Optional<Branch> found = branch(tool, modifier, registries);
        if (found.isEmpty() || !canBuy(tool, found.get(), registries)) {
            return false;
        }
        Branch branch = found.get();
        tool.enchant(branch.modifier(), branch.level() + 1);
        return true;
    }

    /**
     * Refunds levels of one of a tool's branches, every point back
     *
     * @param tool the tool, changed in place
     * @param modifier the branch's modifier
     * @param all whether to refund the whole branch, rather than its top level
     * @param registries the registries, for the modifier tag
     * @return whether anything was refunded
     */
    public static boolean refund(ItemStack tool, ResourceKey<Enchantment> modifier, boolean all, HolderLookup.Provider registries) {
        Optional<Branch> found = branch(tool, modifier, registries);
        if (found.isEmpty() || found.get().level() <= 0) {
            return false;
        }
        Branch branch = found.get();
        int newLevel = all ? 0 : branch.level() - 1;
        EnchantmentHelper.updateEnchantments(tool, enchantments -> enchantments.set(branch.modifier(), newLevel));
        return true;
    }

    /**
     * @param tool the tool
     * @param registries the registries, for the modifier tag
     * @return the most points the tool could ever spend at once: every fork bought to the max down its dearest branch
     */
    public static int fullTreeCost(ItemStack tool, HolderLookup.Provider registries) {
        int total = 0;
        for (List<Branch> fork : tree(tool, registries)) {
            total += fork.stream()
                    .filter(branch -> ModifierConfig.isAllowed(branch.modifier()))
                    .mapToInt(branch -> branch.maxLevel() * branch.cost())
                    .max()
                    .orElse(0);
        }
        return total;
    }

    private static String id(Holder<Enchantment> modifier) {
        return modifier.unwrapKey().map(key -> key.identifier().toString()).orElse("");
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
