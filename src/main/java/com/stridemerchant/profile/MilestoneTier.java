package com.stridemerchant.profile;

public enum MilestoneTier {
    STONE(0),
    IRON(5_000),
    DIAMOND(25_000),
    NETHERITE(100_000),
    ENDER(150_000);

    private final long requiredSteps;

    MilestoneTier(long requiredSteps) {
        this.requiredSteps = requiredSteps;
    }

    public long getRequiredSteps() {
        return requiredSteps;
    }

    public static MilestoneTier getTierForSteps(long lifetimeSteps) {
        MilestoneTier result = STONE;

        for (MilestoneTier tier : values()) {
            if (lifetimeSteps >= tier.requiredSteps) {
                result = tier;
            }
        }

        return result;
    }
}