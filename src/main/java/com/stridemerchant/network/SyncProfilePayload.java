package com.stridemerchant.network;

import com.stridemerchant.StrideMerchant;
import com.stridemerchant.profile.GlobalCreditProfile;
import com.stridemerchant.profile.MilestoneTier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.HashSet;
import java.util.Set;

public record SyncProfilePayload(
        long totalCredits,
        long lifetimeSteps,
        MilestoneTier currentTier,
        Set<String> unlockedShopCategories,
        Set<String> ownedUnlockIds,
        boolean tutorialShown
) implements CustomPacketPayload {

    public static final Type<SyncProfilePayload> TYPE =
            new Type<>(Identifier.parse(StrideMerchant.MOD_ID + ":sync_profile"));

    public static final StreamCodec<FriendlyByteBuf, SyncProfilePayload> CODEC =
            CustomPacketPayload.codec(SyncProfilePayload::write, SyncProfilePayload::new);

    public SyncProfilePayload(GlobalCreditProfile profile) {
        this(
                profile.getTotalCredits(),
                profile.getLifetimeSteps(),
                profile.getCurrentTier(),
                new HashSet<>(profile.getUnlockedShopCategories()),
                new HashSet<>(profile.getOwnedUnlockIds()),
                profile.isTutorialShown()
        );
    }

    private SyncProfilePayload(FriendlyByteBuf buf) {
        this(
                buf.readLong(),
                buf.readLong(),
                buf.readEnum(MilestoneTier.class),
                readStringSet(buf),
                readStringSet(buf),
                buf.readBoolean()
        );
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeLong(totalCredits);
        buf.writeLong(lifetimeSteps);
        buf.writeEnum(currentTier);
        writeStringSet(buf, unlockedShopCategories);
        writeStringSet(buf, ownedUnlockIds);
        buf.writeBoolean(tutorialShown);
    }

    private static Set<String> readStringSet(FriendlyByteBuf buf) {
        int size = buf.readInt();
        Set<String> values = new HashSet<>();

        for (int index = 0; index < size; index++) {
            values.add(buf.readUtf());
        }

        return values;
    }

    private static void writeStringSet(FriendlyByteBuf buf, Set<String> values) {
        buf.writeInt(values.size());

        for (String value : values) {
            buf.writeUtf(value);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}