package site.scalarstudios.lemongritandgrind.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import site.scalarstudios.lemongritandgrind.item.component.LemonGritAndGrindComponents;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.lemongritandgrind.item.component.ToolProgress;
import site.scalarstudios.lemongritandgrind.modifier.Modifiers;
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

    /**
     * 1 experience for every block a tool breaks that it's made for: a pickaxe earns nothing for breaking dirt, and
     * blocks that break instantly don't count
     */
    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity owner) {
        boolean used = super.mineBlock(stack, level, state, pos, owner);
        if (earnsFromBreaking(stack, state, level, pos)) {
            addExperience(stack, owner, 1);
        }
        return used;
    }

    /**
     * @param stack the tool
     * @param state the block it breaks, as it was before breaking
     * @param level the level the block is in
     * @param pos where the block is
     * @return whether breaking the block earns the tool experience: it has to be a block the tool is made for, and one
     * that doesn't break instantly
     */
    public boolean earnsFromBreaking(ItemStack stack, BlockState state, BlockGetter level, BlockPos pos) {
        return this.type.earnsFromBlocks() && state.getDestroySpeed(level, pos) != 0.0F && stack.isCorrectToolForDrops(state);
    }

    /**
     * 1 experience for every block a tool changes with its right-click action: stripping, scraping or unwaxing with an
     * axe, making a path with a shovel, or tilling with a hoe. Hits are counted in ToolExperienceEvents
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        InteractionResult result = super.useOn(context);
        if (this.type.earnsFromBlocks() && result.consumesAction() && !context.getLevel().isClientSide() && context.getPlayer() != null) {
            addExperience(context.getItemInHand(), context.getPlayer(), 1);
        }
        return result;
    }

    /**
     * Gives a tool experience, letting its owner know if that takes it up a level
     *
     * @param stack the tool
     * @param owner the entity using it
     * @param amount the experience to add
     * @return the last modifier the tool gained, or null if it didn't level up or couldn't gain one
     */
    public static Modifiers.@Nullable Gained addExperience(ItemStack stack, LivingEntity owner, int amount) {
        if (!(owner.level() instanceof ServerLevel level) || stack.isEmpty()) {
            return null;
        }
        ToolProgress before = getProgress(stack);
        ToolProgress after = before.withExperience(amount);
        stack.set(LemonGritAndGrindComponents.TOOL_PROGRESS.get(), after);
        if (after.level() <= before.level()) {
            return null;
        }

        // Every level gained rolls a modifier
        Modifiers.Gained gained = null;
        for (int i = before.level(); i < after.level(); i++) {
            Modifiers.Gained rolled = Modifiers.roll(stack, level, owner.getRandom());
            if (rolled != null) {
                gained = rolled;
            }
        }
        if (owner instanceof Player player) {
            Component message = gained == null
                    ? Component.translatable("message.lemongritandgrind.level_up", stack.getHoverName(), after.level())
                    : Component.translatable("message.lemongritandgrind.level_up_modifier", stack.getHoverName(), after.level(), Enchantment.getFullname(gained.modifier(), gained.level()));
            player.sendOverlayMessage(message.copy().withStyle(ChatFormatting.GOLD));
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5F, 1.2F);
        }
        return gained;
    }

    /**
     * Modifiers only come from levelling, so the enchanting table offers nothing for these tools
     */
    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return false;
    }

    /**
     * Modifiers only come from levelling, so enchanted books can't be put on these tools in an anvil
     */
    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return false;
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

        // Switched on modifiers show as enchantments; the switched off ones are listed here
        for (Modifiers.Entry entry : Modifiers.entries(stack)) {
            if (!entry.on()) {
                builder.accept(Component.translatable("tooltip.lemongritandgrind.modifier_off", Enchantment.getFullname(entry.modifier(), entry.level())).withStyle(ChatFormatting.DARK_GRAY));
            }
        }
    }
}
