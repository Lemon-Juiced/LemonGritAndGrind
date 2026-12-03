package site.scalarstudios.lemongritandgrind.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * True when one of this mod's ores is turned on in the config. Used as {"type": "lemongritandgrind:ore_enabled",
 * "ore": "tin"} in the neoforge:conditions of anything that should only load with that ore, such as its biome modifier.
 *
 * @param ore the ore's name: tin or manganese
 */
public record OreEnabledCondition(String ore) implements ICondition {
    public static final MapCodec<OreEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.fieldOf("ore").forGetter(OreEnabledCondition::ore)
    ).apply(i, OreEnabledCondition::new));

    @Override
    public boolean test(IContext context) {
        return switch (this.ore) {
            case "tin" -> LemonGritAndGrindConfig.TIN_ENABLED.getAsBoolean();
            case "manganese" -> LemonGritAndGrindConfig.MANGANESE_ENABLED.getAsBoolean();
            default -> false;
        };
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
