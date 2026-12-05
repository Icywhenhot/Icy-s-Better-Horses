package icy.betterhorses.net.network;

import net.minecraft.network.FriendlyByteBuf;

import java.util.List;

public record StampSyncPayload(List<String> stamps) {

    public static void encode(StampSyncPayload payload, FriendlyByteBuf buf) {
        buf.writeCollection(payload.stamps(), FriendlyByteBuf::writeUtf);
    }

    public static StampSyncPayload decode(FriendlyByteBuf buf) {
        return new StampSyncPayload(buf.readList(FriendlyByteBuf::readUtf));
    }
}
