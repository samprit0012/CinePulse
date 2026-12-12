package com.cinepulse.model.plan;

import com.cinepulse.model.StreamQuality;

public abstract class SubscriptionPlan {
    private final String planId;
    private final String planName;
    private final double monthlyPriceInr;

    protected SubscriptionPlan(String planId, String planName, double monthlyPriceInr) {
        this.planId = planId;
        this.planName = planName;
        this.monthlyPriceInr = monthlyPriceInr;
    }

    public String getPlanId() {
        return planId;
    }

    public String getPlanName() {
        return planName;
    }

    public double getMonthlyPriceInr() {
        return monthlyPriceInr;
    }

    public abstract StreamQuality getMaxStreamQuality();

    public abstract int getMaxOfflineDownloads();

    public abstract boolean canHostWatchParty();

    public abstract boolean hasAds();

    public abstract double calculateAnnualBill();

    public String getSummaryBadge() {
        String dl = getMaxOfflineDownloads() == 0 ? "No Offline DL" : getMaxOfflineDownloads() + " Offline DLs";
        String party = canHostWatchParty() ? "Host Parties" : "Join Only";
        return planName + " | " + getMaxStreamQuality().getLabel() + " | " + dl + " | " + party;
    }

    @Override
    public String toString() {
        return planName + " (₹" + Math.round(monthlyPriceInr) + "/mo)";
    }
}
