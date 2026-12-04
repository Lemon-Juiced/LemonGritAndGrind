package site.scalarstudios.lemongritandgrind.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * A tool's level and the experience it has towards the next one. Levels start at 1, and every tool keeps its progress
 * when its head is swapped.
 *
 * @param level the tool's level
 * @param experience the experience earned since the tool reached its current level
 */
public record ToolProgress(int level, int experience) {
    public static final ToolProgress DEFAULT = new ToolProgress(1, 0);

    public static final Codec<ToolProgress> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("level").forGetter(ToolProgress::level),
            Codec.intRange(0, Integer.MAX_VALUE).fieldOf("experience").forGetter(ToolProgress::experience)
    ).apply(i, ToolProgress::new));

    public static final StreamCodec<ByteBuf, ToolProgress> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ToolProgress::level,
            ByteBufCodecs.VAR_INT, ToolProgress::experience,
            ToolProgress::new
    );

    // Experience for the first level up, and the most any level ever takes
    private static final double FIRST_LEVEL = 8.0;
    private static final double MOST_PER_LEVEL = 1000.0;

    /**
     * @return the experience needed to go from this level to the next
     */
    public int experienceToNextLevel() {
        return experienceToNextLevel(this.level);
    }

    /**
     * A logistic curve: 8 experience for the first level, roughly doubling for the first few levels (8, 16, 31, 61,
     * 114, 205), then growing by less each level (340, 508, 674, 805, 891, 942) and levelling off just under 1000, so
     * a tool never needs more than 1000 blocks or hits for a level
     */
    private static int experienceToNextLevel(int level) {
        double growth = MOST_PER_LEVEL / FIRST_LEVEL - 1.0;
        return (int) Math.round(MOST_PER_LEVEL / (1.0 + growth * Math.pow(2.0, -(level - 1))));
    }

    /**
     * Adds experience, carrying any overflow into as many levels as it covers
     *
     * @param amount the experience to add
     * @return the new progress
     */
    public ToolProgress withExperience(int amount) {
        int level = this.level;
        int experience = this.experience + amount;
        while (experience >= experienceToNextLevel(level)) {
            experience -= experienceToNextLevel(level);
            level++;
        }
        return new ToolProgress(level, experience);
    }
}
