package com.cinepulse.service;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.media.MediaContent;
import com.cinepulse.model.user.BaseUser;
import com.cinepulse.model.user.ViewerUser;
import com.cinepulse.repository.MediaRepository;
import com.cinepulse.repository.UserRepository;
import com.cinepulse.repository.WatchPartyRepository;
import java.util.LinkedHashMap;
import java.util.Map;

public class AnalyticsService {
    private final MediaRepository mediaRepository;
    private final UserRepository userRepository;
    private final WatchPartyRepository watchPartyRepository;

    public AnalyticsService(
            MediaRepository mediaRepository,
            UserRepository userRepository,
            WatchPartyRepository watchPartyRepository) {
        this.mediaRepository = mediaRepository;
        this.userRepository = userRepository;
        this.watchPartyRepository = watchPartyRepository;
    }

    public Map<String, Integer> getMoodEngagementCounts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (MoodTag mood : MoodTag.values()) {
            counts.put(mood.getDisplayName(), 0);
        }
        for (MediaContent m : mediaRepository.findAll()) {
            int scoreBucket = (int) Math.round(m.calculateEngagementScore());
            for (MoodTag tag : m.getMoodTags()) {
                counts.merge(tag.getDisplayName(), scoreBucket, Integer::sum);
            }
        }
        return counts;
    }

    public Map<String, Integer> getFormatBreakdown() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("MOVIE", 0);
        map.put("SERIES", 0);
        map.put("INTERACTIVE", 0);
        map.put("LIVE PREMIERE", 0);
        for (MediaContent m : mediaRepository.findAll()) {
            map.merge(m.getFormatLabel(), 1, Integer::sum);
        }
        return map;
    }

    public Map<String, Integer> getSubscriptionTierCounts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("Free Ad-Supported", 0);
        counts.put("Standard HD", 0);
        counts.put("Cinephile Ultra 4K", 0);
        for (BaseUser u : userRepository.findAll()) {
            if (u instanceof ViewerUser) {
                String planName = ((ViewerUser) u).getSubscriptionPlan().getPlanName();
                counts.merge(planName, 1, Integer::sum);
            }
        }
        return counts;
    }

    public double calculateMonthlyRecurringRevenueInr() {
        double total = 0.0;
        for (BaseUser u : userRepository.findAll()) {
            if (u instanceof ViewerUser) {
                total += ((ViewerUser) u).getSubscriptionPlan().getMonthlyPriceInr();
            }
        }
        return total;
    }

    public double calculateAverageCatalogRating() {
        var all = mediaRepository.findAll();
        if (all.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (MediaContent m : all) {
            sum += m.getAverageRating();
        }
        return Math.round((sum / all.size()) * 100.0) / 100.0;
    }

    public int getActiveWatchPartyCount() {
        return watchPartyRepository.findAll().size();
    }

    public int getTotalCatalogCount() {
        return mediaRepository.findAll().size();
    }
}
