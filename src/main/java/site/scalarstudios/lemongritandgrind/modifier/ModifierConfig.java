package site.scalarstudios.lemongritandgrind.modifier;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * How tools earn and spend upgrade points, and which modifiers they can buy. Set by the server and synced to players, so
 * the upgrade screen shows the server's costs. Turning a modifier off stops tools buying it from then on; tools that
 * already have it keep it, and can still refund it.
 */
public class ModifierConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static {
        BUILDER.comment(" Modifiers that change what blocks and mobs drop. Set any of these to false to stop tools buying them.").push("drops");
    }

    public static final ModConfigSpec.BooleanValue AUTO_SMELT = BUILDER.comment(" Auto-Smelt: blocks drop what they'd smelt into").define("autoSmelt", true);
    public static final ModConfigSpec.BooleanValue SILK_TOUCH = BUILDER.comment(" Silk Touch: blocks drop themselves").define("silkTouch", true);
    public static final ModConfigSpec.BooleanValue FORTUNE = BUILDER.comment(" Fortune: more drops from ores and crops").define("fortune", true);
    public static final ModConfigSpec.BooleanValue LOOTING = BUILDER.comment(" Looting: more drops from mobs").define("looting", true);
    public static final ModConfigSpec.BooleanValue BEHEADING = BUILDER.comment(" Beheading: claymore kills can drop the mob's head").define("beheading", true);
    public static final ModConfigSpec.BooleanValue FIRE_ASPECT = BUILDER.comment(" Fire Aspect: sets mobs on fire, so they drop cooked food").define("fireAspect", true);

    static {
        BUILDER.pop();
    }

    // Any other modifier, by enchantment id
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DISABLED = BUILDER
            .comment(
                    " Any other modifiers tools should never be able to buy, by enchantment id, such as \"minecraft:mending\" or",
                    " \"lemongritandgrind:leeching\". The modifiers tools can buy are listed in the",
                    " lemongritandgrind:modifiers enchantment tag, which a datapack can change."
            )
            .defineList("disabledModifiers", List.of(), () -> "minecraft:mending", value -> value instanceof String);

    public static final ModConfigSpec.IntValue MULTILEVEL_MAX_LEVEL = BUILDER
            .comment(
                    " The highest level a modifier that has more than one level, such as Sharpness or Efficiency, can reach",
                    " on a tool, even past its usual max. A modifier whose usual max is already higher keeps that instead.",
                    " Modifiers with only one level, such as Silk Touch or Mending, aren't changed, and neither is Beheading,",
                    " which already drops a head every time at V."
            )
            .defineInRange("multilevelMaxLevel", 10, 1, 10);

    public static final ModConfigSpec.IntValue POINTS_PER_LEVEL = BUILDER
            .comment(" The upgrade points a tool earns each time it levels up. Tools have no level cap, so they keep earning them.")
            .defineInRange("pointsPerLevel", 1, 1, 100);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> POINT_COSTS = BUILDER
            .comment(
                    " What each level of a modifier costs in upgrade points, as \"enchantment id=cost\". Any modifier not",
                    " listed costs by how rare vanilla makes it: 1 for common ones like Efficiency, 2 for uncommon ones like",
                    " Unbreaking, 3 for rare ones like Fortune and 4 for very rare ones like Silk Touch. Changing a cost",
                    " changes it for points already spent too, so a tool can end up owing points until something is refunded."
            )
            .defineList("pointCosts", List.of("minecraft:mending=6"), () -> "minecraft:mending=6", ModifierConfig::isCostEntry);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private static boolean isCostEntry(Object value) {
        if (!(value instanceof String entry)) {
            return false;
        }
        int split = entry.lastIndexOf('=');
        if (split <= 0 || Identifier.tryParse(entry.substring(0, split).trim()) == null) {
            return false;
        }
        try {
            return Integer.parseInt(entry.substring(split + 1).trim()) >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * @param modifier the modifier's enchantment
     * @return the upgrade points each of its levels costs
     */
    public static int pointCost(Holder<Enchantment> modifier) {
        String id = modifier.unwrapKey().map(key -> key.identifier().toString()).orElse("");
        for (String entry : POINT_COSTS.get()) {
            int split = entry.lastIndexOf('=');
            if (split > 0 && entry.substring(0, split).trim().equals(id)) {
                return Integer.parseInt(entry.substring(split + 1).trim());
            }
        }
        // Vanilla's weights: 10 common, 5 uncommon, 2 rare, 1 very rare
        int weight = modifier.value().getWeight();
        if (weight >= 10) {
            return 1;
        } else if (weight >= 5) {
            return 2;
        } else if (weight >= 2) {
            return 3;
        }
        return 4;
    }

    /**
     * @param modifier the modifier's enchantment
     * @return whether tools may buy it
     */
    public static boolean isAllowed(Holder<Enchantment> modifier) {
        ResourceKey<Enchantment> key = modifier.unwrapKey().orElse(null);
        if (key == null) {
            return false;
        }
        String id = key.identifier().toString();
        return switch (id) {
            case "lemongritandgrind:auto_smelt" -> AUTO_SMELT.getAsBoolean();
            case "minecraft:silk_touch" -> SILK_TOUCH.getAsBoolean();
            case "minecraft:fortune" -> FORTUNE.getAsBoolean();
            case "minecraft:looting" -> LOOTING.getAsBoolean();
            case "lemongritandgrind:beheading" -> BEHEADING.getAsBoolean();
            case "minecraft:fire_aspect" -> FIRE_ASPECT.getAsBoolean();
            default -> !DISABLED.get().contains(id);
        };
    }

    /**
     * @param modifier the modifier's enchantment
     * @return the highest level tools can buy it to
     */
    public static int maxLevel(Holder<Enchantment> modifier) {
        int usual = modifier.value().getMaxLevel();
        // Beheading is a sure head at its usual max of V, so going past it would do nothing
        if (usual <= 1 || modifier.is(Modifiers.BEHEADING)) {
            return usual;
        }
        return Math.max(usual, MULTILEVEL_MAX_LEVEL.getAsInt());
    }
}
