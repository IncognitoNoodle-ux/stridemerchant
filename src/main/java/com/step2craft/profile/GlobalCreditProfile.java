package com.step2craft.profile;

public class GlobalCreditProfile {

    private long totalCredits;
    private long lifetimeSteps;

    public GlobalCreditProfile() {
        this.totalCredits = 0;
        this.lifetimeSteps = 0;
    }

    public long getTotalCredits() {
        return totalCredits;
    }

    public long getLifetimeSteps() {
        return lifetimeSteps;
    }
}