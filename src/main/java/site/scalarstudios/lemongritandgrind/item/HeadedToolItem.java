package site.scalarstudios.lemongritandgrind.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import site.scalarstudios.lemongritandgrind.item.component.LemonGritAndGrindComponents;
import site.scalarstudios.lemongritandgrind.item.component.ToolProgress;
import site.scalarstudios.lemongritandgrind.tool.ToolHead;
import site.scalarstudios.lemongritandgrind.tool.ToolType;

import java.util.function.Consumer;

/**
 * A tool with a head that earns experience as it's used. There's one of these items for every tool type and head (such
 * as copper_pickaxe), each set up like the vanilla tool of that tier. Swapping the head at the Tool Forge turns the
 * tool into the item for its new head, keeping its level, experience, enchantments and name.
 */
public class HeadedToolItem extends Item {
    private final ToolType type;
    private final ToolHead head;

    public HeadedToolItem(ToolType type, ToolHead head, Properties properties) {
        super(properties);
        this.type = type;
        this.head = head;
    }

    public ToolType getType() {
        return this.type;
    }

    public ToolHead getHead() {
        return this.head;
    }

    public static ToolProgress getProgress(ItemStack stack) {
        return stack.getOrDefault(LemonGritAndGrindComponents.TOOL_PROGRESS.get(), ToolProgress.DEFAULT);
    }

    /**
     * Makes a copy of a tool with a new head. The new head comes undamaged, and the tool keeps its level, experience,
     * enchantments and any name given to it in an anvil.
     *
     * @param stack the tool to copy
     * @param head the head to put on it
     * @return the tool with its new head
     */
    public ItemStack withHead(ItemStack stack, ToolHead head) {
        ItemStack result = stack.transmuteCopy(LemonGritAndGrindItems.tool(this.type, head).get(), 1);
        result.remove(DataComponents.DAMAGE);
        return result;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity owner) {
        boolean used = super.mineBlock(stack, level, state, pos, owner);
        // Only work the tool is made for counts: a pickaxe earns nothing for breaking dirt
        if (!this.type.isWeapon() && state.getDestroySpeed(level, pos) != 0.0F && stack.isCorrectToolForDrops(state)) {
            addExperience(stack, owner, 1);
        }
        return used;
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity mob, LivingEntity attacker) {
        super.hurtEnemy(stack, mob, attacker);
        if (this.type.isWeapon()) {
            addExperience(stack, attacker, 1);
        }
    }

    /**
     * Gives a tool experience, letting its owner know if that takes it up a level
     *
     * @param stack the tool
     * @param owner the entity using it
     * @param amount the experience to add
     */
    private static void addExperience(ItemStack stack, LivingEntity owner, int amount) {
        if (!(owner.level() instanceof ServerLevel level) || stack.isEmpty()) {
            return;
        }
        ToolProgress before = getProgress(stack);
        ToolProgress after = before.withExperience(amount);
        stack.set(LemonGritAndGrindComponents.TOOL_PROGRESS.get(), after);
        if (after.level() > before.level() && owner instanceof Player player) {
            player.sendOverlayMessage(Component.translatable("message.lemongritandgrind.level_up", stack.getHoverName(), after.level()).withStyle(ChatFormatting.GOLD));
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5F, 1.2F);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        ToolProgress progress = getProgress(stack);
        builder.accept(Component.translatable("tooltip.lemongritandgrind.head", this.head.displayName()).withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("tooltip.lemongritandgrind.level", progress.level(), progress.experience(), progress.experienceToNextLevel()).withStyle(ChatFormatting.GRAY));

        ToolHead next = this.head.next();
        if (next != null) {
            if (progress.level() >= next.requiredLevel()) {
                builder.accept(Component.translatable("tooltip.lemongritandgrind.next_head_ready", next.displayName()).withStyle(ChatFormatting.GREEN));
            } else {
                builder.accept(Component.translatable("tooltip.lemongritandgrind.next_head_locked", next.displayName(), next.requiredLevel()).withStyle(ChatFormatting.DARK_GRAY));
            }
        }
    }
}
