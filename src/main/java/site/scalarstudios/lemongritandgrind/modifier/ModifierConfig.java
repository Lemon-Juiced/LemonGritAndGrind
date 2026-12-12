package site.scalarstudios.lemongritandgrind.modifier;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * Which modifiers tools can roll when they level up. Set by the server and synced to players. Turning a modifier
 * off stops tools from rolling it from then on; tools that already have it keep it.
 */
public class ModifierConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static {
        BUILDER.comment(" Modifiers that change what blocks and mobs drop. Set any of these to false to stop tools rolling them.").push("drops");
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
                    " Any other modifiers tools should never roll, by enchantment id, such as \"minecraft:mending\" or",
                    " \"lemongritandgrind:leeching\". The modifiers tools can roll are listed in the",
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

    public static final ModConfigSpec SPEC = BUILDER.build();

    /**
     * @param modifier the modifier's enchantment
     * @return whether tools may roll it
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
     * @return the highest level tools can raise it to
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
