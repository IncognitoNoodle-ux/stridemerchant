package com.step2craft.profile;

public class GlobalCreditProfile {

    private long totalCredits;
    private long lifetimeSteps;
    private MilestoneTier currentTier;

    public GlobalCreditProfile() {
        this.totalCredits = 0;
        this.lifetimeSteps = 0;
        this.currentTier = MilestoneTier.STONE;
    }

    public long getTotalCredits() {
        return totalCredits;
    }

    public long getLifetimeSteps() {
        return lifetimeSteps;
    }

    public MilestoneTier getCurrentTier() {

        if (currentTier == null) {
            currentTier = MilestoneTier.getTierForSteps(lifetimeSteps);
        }

        return currentTier;
    }

    public void addSteps(long stepsToAdd) {

        if (stepsToAdd <= 0) {
            return;
        }

        lifetimeSteps += stepsToAdd;
        updateCurrentTier();
    }

    private void updateCurrentTier() {

        MilestoneTier newTier =
                MilestoneTier.getTierForSteps(lifetimeSteps);

        if (newTier != getCurrentTier()) {

            System.out.println(
                    "[Step2Craft] Milestone tier changed: "
                            + getCurrentTier()
                            + " -> "
                            + newTier
            );

            currentTier = newTier;
        }
    }
}