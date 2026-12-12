package com.cinepulse.model.plan;

import com.cinepulse.model.StreamQuality;

public class FreeAdPlan extends SubscriptionPlan {
    public FreeAdPlan() {
        super("PLAN_FREE", "Free Ad-Supported", 0.0);
    }

    @Override
    public StreamQuality getMaxStreamQuality() {
        return StreamQuality.SD_480P;
    }

    @Override
    public int getMaxOfflineDownloads() {
        return 0;
    }

    @Override
    public boolean canHostWatchParty() {
        return false;
    }

    @Override
    public boolean hasAds() {
        return true;
    }

    @Override
    public double calculateAnnualBill() {
        return 0.0;
    }
}
