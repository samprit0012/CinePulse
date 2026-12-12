package com.cinepulse.model.user;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.plan.SubscriptionPlan;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ViewerUser extends BaseUser {
    private SubscriptionPlan subscriptionPlan;
    private MoodTag favoriteMood;
    private final List<String> watchlistMediaIds;
    private final Set<String> downloadedMediaIds;
    private final Map<String, Integer> playbackProgressPercent;

    public ViewerUser(String userId, String displayName, String email, String passwordHash, SubscriptionPlan subscriptionPlan, MoodTag favoriteMood) {
        super(userId, displayName, email, passwordHash);
        this.subscriptionPlan = subscriptionPlan;
        this.favoriteMood = favoriteMood;
        this.watchlistMediaIds = new ArrayList<>();
        this.downloadedMediaIds = new HashSet<>();
        this.playbackProgressPercent = new HashMap<>();
    }

    public SubscriptionPlan getSubscriptionPlan() {
        return subscriptionPlan;
    }

    public void setSubscriptionPlan(SubscriptionPlan subscriptionPlan) {
        this.subscriptionPlan = subscriptionPlan;
    }

    public String getPlanId() {
        return subscriptionPlan.getPlanId();
    }

    public MoodTag getFavoriteMood() {
        return favoriteMood;
    }

    public void setFavoriteMood(MoodTag favoriteMood) {
        this.favoriteMood = favoriteMood;
    }

    public List<String> getWatchlistMediaIds() {
        return Collections.unmodifiableList(watchlistMediaIds);
    }

    public boolean toggleWatchlist(String mediaId) {
        if (watchlistMediaIds.contains(mediaId)) {
            watchlistMediaIds.remove(mediaId);
            return false;
        }
        watchlistMediaIds.add(mediaId);
        return true;
    }

    public boolean isInWatchlist(String mediaId) {
        return watchlistMediaIds.contains(mediaId);
    }

    public Set<String> getDownloadedMediaIds() {
        return Collections.unmodifiableSet(downloadedMediaIds);
    }

    public boolean addDownload(String mediaId) {
        if (downloadedMediaIds.contains(mediaId)) {
            return true;
        }
        if (downloadedMediaIds.size() >= subscriptionPlan.getMaxOfflineDownloads()) {
            return false;
        }
        return downloadedMediaIds.add(mediaId);
    }

    public boolean removeDownload(String mediaId) {
        return downloadedMediaIds.remove(mediaId);
    }

    public boolean isDownloaded(String mediaId) {
        return downloadedMediaIds.contains(mediaId);
    }

    public void updatePlaybackProgress(String mediaId, int percent) {
        playbackProgressPercent.put(mediaId, Math.max(0, Math.min(100, percent)));
    }

    public int getPlaybackProgress(String mediaId) {
        return playbackProgressPercent.getOrDefault(mediaId, 0);
    }

    public Map<String, Integer> getAllPlaybackProgress() {
        return Collections.unmodifiableMap(playbackProgressPercent);
    }

    @Override
    public String getRoleLabel() {
        return "Viewer • " + subscriptionPlan.getPlanName();
    }

    @Override
    public boolean canAccessAdminPanel() {
        return false;
    }
}
