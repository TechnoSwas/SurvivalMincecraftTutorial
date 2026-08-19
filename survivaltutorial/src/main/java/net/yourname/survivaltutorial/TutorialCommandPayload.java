package net.yourname.survivaltutorial;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client-to-server packet sent when the player interacts with the tutorial GUI.
 */
public record TutorialCommandPayload(Action action) implements CustomPacketPayload {

    public enum Action {
        SKIP_FORWARD,
        SKIP_BACKWARD,
        RESET,
        TOGGLE_VISIBLE
    }

    public static final ResourceLocation ID_LOCATION =
        ResourceLocation.fromNamespaceAndPath("survivaltutorial", "command");

    public static final CustomPacketPayload.Type<TutorialCommandPayload> TYPE =
        new CustomPacketPayload.Type<>(ID_LOCATION);

    public static final StreamCodec<FriendlyByteBuf, TutorialCommandPayload> STREAM_CODEC =
        StreamCodec.of(
            (buf, payload) -> buf.writeVarInt(payload.action().ordinal()),
            buf -> {
                int ordinal = buf.readVarInt();
                Action[] values = Action.values();
                Action action = (ordinal >= 0 && ordinal < values.length)
                    ? values[ordinal] : Action.TOGGLE_VISIBLE;
                return new TutorialCommandPayload(action);
            }
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
