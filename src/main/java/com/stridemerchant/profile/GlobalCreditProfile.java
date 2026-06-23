package com.stridemerchant.profile;

import com.stridemerchant.shop.ShopCategory;

import java.util.HashSet;
import java.util.Set;

public class GlobalCreditProfile {

    private long totalCredits;
    private long lifetimeSteps;
    private MilestoneTier currentTier;
    private Set<String> unlockedShopCategories;
    private Set<String> ownedUnlockIds;
    private boolean tutorialShown;

    public GlobalCreditProfile() {
        this.totalCredits = 0;
        this.lifetimeSteps = 0;
        this.currentTier = MilestoneTier.STONE;
        this.unlockedShopCategories = new HashSet<>();
        this.ownedUnlockIds = new HashSet<>();
        this.tutorialShown = false;
        rebuildUnlockedShopCategories();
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

    public Set<String> getUnlockedShopCategories() {
        if (unlockedShopCategories == null) {
            unlockedShopCategories = new HashSet<>();
            rebuildUnlockedShopCategories();
        }

        return unlockedShopCategories;
    }

    public Set<String> getOwnedUnlockIds() {
        if (ownedUnlockIds == null) {
            ownedUnlockIds = new HashSet<>();
        }

        return ownedUnlockIds;
    }

    public boolean isTutorialShown() {
        return tutorialShown;
    }

    public void setTutorialShown(boolean tutorialShown) {
        this.tutorialShown = tutorialShown;
    }

    public boolean hasShopCategory(ShopCategory category) {
        return getUnlockedShopCategories().contains(category.getId());
    }

    public boolean hasUnlock(String unlockId) {
        return getOwnedUnlockIds().contains(unlockId);
    }

    public void unlockShopCategory(ShopCategory category) {
        if (category == null) {
            return;
        }

        boolean added = getUnlockedShopCategories().add(category.getId());

        if (added) {
            System.out.println("[StrideMerchant] Shop category unlocked: " + category.getId());
        }
    }

    public void addSteps(long stepsToAdd) {
        if (stepsToAdd <= 0) {
            return;
        }

        lifetimeSteps += stepsToAdd;

        long creditsToAdd = stepsToAdd / 100;
        addCredits(creditsToAdd);

        updateCurrentTier();
        rebuildUnlockedShopCategories();
    }

    public void undoSteps(long stepsToRemove) {
        if (stepsToRemove <= 0) {
            return;
        }

        long actualStepsToRemove = Math.min(stepsToRemove, lifetimeSteps);
        lifetimeSteps -= actualStepsToRemove;

        long creditsToRemove = actualStepsToRemove / 100;
        totalCredits = Math.max(0, totalCredits - creditsToRemove);

        updateCurrentTier();
        rebuildUnlockedShopCategories();

        System.out.println("[StrideMerchant] Undid last step entry: " + actualStepsToRemove);
    }

    public void resetProgress() {
        totalCredits = 0;
        lifetimeSteps = 0;
        currentTier = MilestoneTier.STONE;
        tutorialShown = false;

        getOwnedUnlockIds().clear();

        if (unlockedShopCategories == null) {
            unlockedShopCategories = new HashSet<>();
        }

        rebuildUnlockedShopCategories();

        System.out.println("[StrideMerchant] Profile progress reset.");
    }

    public void addCredits(long creditsToAdd) {
        if (creditsToAdd <= 0) {
            return;
        }

        totalCredits += creditsToAdd;
    }

    public boolean canAfford(long cost) {
        return cost >= 0 && totalCredits >= cost;
    }

    public boolean spendCredits(long cost) {
        if (cost <= 0) {
            return false;
        }

        if (!canAfford(cost)) {
            return false;
        }

        totalCredits -= cost;
        return true;
    }

    public void addUnlock(String unlockId) {
        if (unlockId == null || unlockId.isBlank()) {
            return;
        }

        boolean added = getOwnedUnlockIds().add(unlockId);

        if (added) {
            System.out.println("[StrideMerchant] Unlock owned: " + unlockId);
        }
    }

    private void updateCurrentTier() {
        MilestoneTier newTier = MilestoneTier.getTierForSteps(lifetimeSteps);

        if (newTier != getCurrentTier()) {
            System.out.println(
                    "[StrideMerchant] Milestone tier changed: "
                            + getCurrentTier()
                            + " -> "
                            + newTier
            );

            currentTier = newTier;
        }
    }

    private void rebuildUnlockedShopCategories() {
        if (unlockedShopCategories == null) {
            unlockedShopCategories = new HashSet<>();
        }

        unlockedShopCategories.clear();

        MilestoneTier tier = getCurrentTier();

        unlockedShopCategories.add(ShopCategory.STONE.getId());

        if (tier.ordinal() >= MilestoneTier.IRON.ordinal()) {
            unlockedShopCategories.add(ShopCategory.IRON.getId());
        }

        if (tier.ordinal() >= MilestoneTier.DIAMOND.ordinal()) {
            unlockedShopCategories.add(ShopCategory.DIAMOND.getId());
        }

        if (tier.ordinal() >= MilestoneTier.NETHERITE.ordinal()) {
            unlockedShopCategories.add(ShopCategory.NETHERITE.getId());
        }

        if (tier.ordinal() >= MilestoneTier.ENDER.ordinal()) {
            unlockedShopCategories.add(ShopCategory.ENDER.getId());
        }
    }
}