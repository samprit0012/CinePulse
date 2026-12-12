package com.cinepulse.model.plan;

import com.cinepulse.model.StreamQuality;

public class CinephileUltraPlan extends SubscriptionPlan {
    public CinephileUltraPlan() {
        super("PLAN_ULTRA", "Cinephile Ultra 4K", 599.0);
    }

    @Override
    public StreamQuality getMaxStreamQuality() {
        return StreamQuality.UHD_4K;
    }

    @Override
    public int getMaxOfflineDownloads() {
        return 10;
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
        return Math.round(getMonthlyPriceInr() * 12 * 0.85);
    }
}
