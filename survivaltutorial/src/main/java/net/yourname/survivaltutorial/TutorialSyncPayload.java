package net.yourname.survivaltutorial;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A small server-to-client packet that tells the client:
 *   - which step index the player is on
 *   - whether the tutorial is completed
 *   - whether the tutorial HUD should be visible
 *
 * <p>Sent whenever the player's tutorial state changes, and on login.
 */
public record TutorialSyncPayload(int stepOrdinal, boolean completed, boolean visible)
        implements CustomPacketPayload {

    public static final ResourceLocation ID_LOCATION =
        ResourceLocation.fromNamespaceAndPath("survivaltutorial", "sync");

    public static final CustomPacketPayload.Type<TutorialSyncPayload> TYPE =
        new CustomPacketPayload.Type<>(ID_LOCATION);

    /** StreamCodec for encoding/decoding over the network */
    public static final StreamCodec<FriendlyByteBuf, TutorialSyncPayload> STREAM_CODEC =
        StreamCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.stepOrdinal());
                buf.writeBoolean(payload.completed());
                buf.writeBoolean(payload.visible());
            },
            buf -> new TutorialSyncPayload(
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readBoolean()
            )
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
