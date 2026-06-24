package com.stridemerchant.network;

import com.stridemerchant.StrideMerchant;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ProfileActionPayload(Action action, long amount) implements CustomPacketPayload {

    public enum Action {
        ADD_STEPS,
        UNDO_STEPS,
        RESET_PROFILE,
        COMPLETE_TUTORIAL
    }

    public static final Type<ProfileActionPayload> TYPE =
            new Type<>(Identifier.parse(StrideMerchant.MOD_ID + ":profile_action"));

    public static final StreamCodec<FriendlyByteBuf, ProfileActionPayload> CODEC =
            CustomPacketPayload.codec(ProfileActionPayload::write, ProfileActionPayload::new);

    private ProfileActionPayload(FriendlyByteBuf buf) {
        this(buf.readEnum(Action.class), buf.readLong());
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeEnum(action);
        buf.writeLong(amount);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}