package org.knnk.pos.loyalty.domain;

public final class LoyaltyTiers {

    private LoyaltyTiers() {
    }

    public static String tierFor(long points) {
        if (points >= 5000) {
            return "GOLD";
        }
        if (points >= 1000) {
            return "SILVER";
        }
        return "BRONZE";
    }
}
