package site.scalarstudios.lemongritandgrind.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Settings read once at startup, before worlds and datapacks load, so they can decide what generates in the world
 */
public class LemonGritAndGrindConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // Whether this mod's tin exists at all
    public static final ModConfigSpec.BooleanValue TIN_ENABLED = BUILDER
            .comment(
                    " Whether this mod adds tin. When off, Tin Ore doesn't generate in new chunks and the tin items and blocks",
                    " are left out of the creative tab. Bronze Alloy is made with any item in the c:ingots/tin tag, so it can",
                    " still be made with another mod's tin. Needs a restart to take effect."
            )
            .define("tinEnabled", true);

    // Whether this mod's manganese exists at all
    public static final ModConfigSpec.BooleanValue MANGANESE_ENABLED = BUILDER
            .comment(
                    " Whether this mod adds manganese. When off, Manganese Ore doesn't generate in new chunks and the manganese",
                    " items and blocks are left out of the creative tab. Steel Alloy is made with any item in the",
                    " c:ingots/manganese tag, so it can still be made with another mod's manganese. Needs a restart to take",
                    " effect."
            )
            .define("manganeseEnabled", true);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
