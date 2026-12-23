package site.scalarstudios.lemongritandgrind.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;
import site.scalarstudios.lemongritandgrind.item.HeadedToolItem;
import site.scalarstudios.lemongritandgrind.modifier.Modifiers;

/**
 * Sent by the upgrade screen when the player buys or refunds a level of one of the branches of the tool in their hand.
 * The server checks it all again, so a client can't buy what it can't afford.
 *
 * @param hand the hand holding the tool
 * @param modifier the branch's modifier
 * @param action what to do with it
 */
public record UpgradePayload(InteractionHand hand, ResourceKey<Enchantment> modifier, Action action) implements CustomPacketPayload {
    public static final Type<UpgradePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(LemonGritAndGrind.MODID, "upgrade"));

    public static final StreamCodec<ByteBuf, UpgradePayload> STREAM_CODEC = StreamCodec.composite(
            InteractionHand.STREAM_CODEC, UpgradePayload::hand,
            ResourceKey.streamCodec(Registries.ENCHANTMENT), UpgradePayload::modifier,
            ByteBufCodecs.idMapper(id -> Action.values()[Math.clamp(id, 0, Action.values().length - 1)], Action::ordinal), UpgradePayload::action,
            UpgradePayload::new
    );

    public enum Action {
        // Buys the branch's next level
        BUY,
        // Refunds the branch's top level
        REFUND,
        // Refunds the whole branch
        REFUND_ALL
    }

    @Override
    public Type<UpgradePayload> type() {
        return TYPE;
    }

    /**
     * Runs on the server, on the main thread
     */
    public static void handle(UpgradePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack tool = player.getItemInHand(payload.hand());
        if (!(tool.getItem() instanceof HeadedToolItem)) {
            return;
        }
        boolean changed = switch (payload.action()) {
            case BUY -> Modifiers.buy(tool, payload.modifier(), player.registryAccess());
            case REFUND -> Modifiers.refund(tool, payload.modifier(), false, player.registryAccess());
            case REFUND_ALL -> Modifiers.refund(tool, payload.modifier(), true, player.registryAccess());
        };
        if (changed) {
            boolean bought = payload.action() == Action.BUY;
            player.level().playSound(null, player.blockPosition(), bought ? SoundEvents.ENCHANTMENT_TABLE_USE : SoundEvents.GRINDSTONE_USE,
                    SoundSource.PLAYERS, bought ? 0.8F : 0.6F, bought ? 1.0F : 1.4F);
        }
    }
}
