package net.gobies.moreartifacts.network;

import net.gobies.moreartifacts.item.artifacts.GrimoireItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

@SuppressWarnings("unused")
public class SummonSwordBindMessage {

    public SummonSwordBindMessage() {}

    public SummonSwordBindMessage(FriendlyByteBuf buffer) {}

    public static void buffer(SummonSwordBindMessage message, FriendlyByteBuf buffer) {}

    public static void handle(SummonSwordBindMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();

            if (player != null) {
                GrimoireItem.toggleSword(player);
            }
        });

        context.setPacketHandled(true);
    }
}