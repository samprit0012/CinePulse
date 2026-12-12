package com.cinepulse.model.plan;

import com.cinepulse.model.StreamQuality;

public class StandardPlan extends SubscriptionPlan {
    public StandardPlan() {
        super("PLAN_STD", "Standard HD", 299.0);
    }

    @Override
    public StreamQuality getMaxStreamQuality() {
        return StreamQuality.HD_1080P;
    }

    @Override
    public int getMaxOfflineDownloads() {
        return 3;
    }

    @Override
    public boolean canHostWatchParty() {
        return true;
    }

    @Override
    public boolean hasAds() {
        return false;
    }

    @Override
    public double calculateAnnualBill() {
        return Math.round(getMonthlyPriceInr() * 12 * 0.90);
    }
}
