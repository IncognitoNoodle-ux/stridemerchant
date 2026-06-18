package com.step2craft.profile;

public enum MilestoneTier {
    STONE(0),
    IRON(1_000),
    DIAMOND(10_000),
    NETHERITE(50_000),
    ENDER(75_000);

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