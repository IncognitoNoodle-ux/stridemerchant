package com.stridemerchant.network;

import com.stridemerchant.StrideMerchant;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record BuyUnlockPayload(String unlockId) implements CustomPacketPayload {

    public static final Type<BuyUnlockPayload> TYPE =
            new Type<>(Identifier.parse(StrideMerchant.MOD_ID + ":buy_unlock"));

    public static final StreamCodec<FriendlyByteBuf, BuyUnlockPayload> CODEC =
            CustomPacketPayload.codec(BuyUnlockPayload::write, BuyUnlockPayload::new);

    private BuyUnlockPayload(FriendlyByteBuf buf) {
        this(buf.readUtf());
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeUtf(unlockId);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}