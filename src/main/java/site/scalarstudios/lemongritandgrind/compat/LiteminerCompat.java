package site.scalarstudios.lemongritandgrind.compat;

import com.iamkaf.liteminer.api.event.LiteminerEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import site.scalarstudios.lemongritandgrind.item.HeadedToolItem;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lets tools earn experience for every block LiteMiner vein mines, not just the first. LiteMiner breaks the first block
 * the normal way, which already counts in HeadedToolItem.mineBlock, then sets the rest of the vein to air itself,
 * so the tool never hears about them. Vein stripping, scraping, pathing and tilling go through the tool's own
 * right-click, so they already count.
 *
 * Each block LiteMiner is about to break is checked while it's still there, the same way as normal mining, and once the
 * vein is done the tool earns 1 experience for each of those it actually broke, all at once. Only loaded when LiteMiner
 * is installed.
 */
public class LiteminerCompat {
    public static final String MODID = "liteminer";

    // The blocks in each player's current vein that will earn experience if they're broken
    private static final Map<UUID, Set<BlockPos>> EARNING = new ConcurrentHashMap<>();

    public static void init() {
        LiteminerEvents.ALLOW_BLOCK.register(context -> {
            Player player = context.player();
            ItemStack tool = context.tool();
            if (context.operation() == LiteminerEvents.Operation.BREAK && !context.level().isClientSide() && !player.isCreative()
                    && tool.getItem() instanceof HeadedToolItem item
                    && item.earnsFromBreaking(tool, context.state(), context.level(), context.pos())) {
                EARNING.computeIfAbsent(player.getUUID(), uuid -> new HashSet<>()).add(context.pos().immutable());
            }
            // Never stops LiteMiner breaking a block, only watches
            return InteractionResult.PASS;
        });

        LiteminerEvents.AFTER_VEINMINE.register(context -> {
            Set<BlockPos> earning = EARNING.remove(context.player().getUUID());
            if (earning == null || context.operation() != LiteminerEvents.Operation.BREAK) {
                return;
            }
            int broken = (int) context.processed().stream().filter(earning::contains).count();
            // LiteMiner always breaks with the main hand, and gives no hand for breaking (only for right-click veins).
            // Empty if the vein broke the tool
            ItemStack tool = context.player().getMainHandItem();
            if (broken > 0 && tool.getItem() instanceof HeadedToolItem) {
                HeadedToolItem.addExperience(tool, context.player(), broken);
            }
        });
    }
}
