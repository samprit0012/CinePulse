package com.cinepulse.service;

import com.cinepulse.collection.BoundedWatchHistory;
import com.cinepulse.model.Downloadable;
import com.cinepulse.model.StreamQuality;
import com.cinepulse.model.WatchHistoryEntry;
import com.cinepulse.model.media.LivePremiereEvent;
import com.cinepulse.model.media.MediaContent;
import com.cinepulse.model.user.BaseUser;
import com.cinepulse.model.user.ViewerUser;
import com.cinepulse.repository.WatchHistoryRepository;
import java.util.List;
import java.util.UUID;

public class PlaybackService {
    private final WatchHistoryRepository watchHistoryRepository;

    public PlaybackService(WatchHistoryRepository watchHistoryRepository) {
        this.watchHistoryRepository = watchHistoryRepository;
    }

    public StreamQuality resolveEffectiveQuality(BaseUser user, MediaContent media) {
        if (user instanceof ViewerUser) {
            ViewerUser viewer = (ViewerUser) user;
            StreamQuality planCap = viewer.getSubscriptionPlan().getMaxStreamQuality();
            StreamQuality mediaMax = media.getMaxAvailableQuality();
            return planCap.getRank() <= mediaMax.getRank() ? planCap : mediaMax;
        }
        return media.getMaxAvailableQuality();
    }

    public String startPlaybackSession(BaseUser user, MediaContent media, int progressPercent) {
        media.incrementViews();
        if (user instanceof ViewerUser) {
            ((ViewerUser) user).updatePlaybackProgress(media.getMediaId(), progressPercent);
        }
        String histId = "HIS-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        WatchHistoryEntry entry = new WatchHistoryEntry(
                histId, user.getUserId(), media.getMediaId(), media.getTitle(), progressPercent);
        watchHistoryRepository.recordWatch(user.getUserId(), entry);
        StreamQuality quality = resolveEffectiveQuality(user, media);
        String adNotice = (user instanceof ViewerUser && ((ViewerUser) user).getSubscriptionPlan().hasAds())
                ? " [Ad-Supported Stream]"
                : " [Ad-Free]";
        return "Streaming at " + quality.getLabel() + adNotice + " • " + media.playPreview();
    }

    public String requestOfflineDownload(BaseUser user, MediaContent media) {
        if (!(media instanceof Downloadable)) {
            return "Offline download unavailable: " + media.getFormatLabel() + " titles are live-only streams.";
        }
        if (!(user instanceof ViewerUser)) {
            return "Admin preview: " + ((Downloadable) media).prepareOfflinePackage(media.getMaxAvailableQuality());
        }
        ViewerUser viewer = (ViewerUser) user;
        int limit = viewer.getSubscriptionPlan().getMaxOfflineDownloads();
        if (limit <= 0) {
            return "Upgrade required: " + viewer.getSubscriptionPlan().getPlanName() + " does not include offline downloads.";
        }
        if (viewer.isDownloaded(media.getMediaId())) {
            return "Already saved offline: " + media.getTitle();
        }
        boolean added = viewer.addDownload(media.getMediaId());
        if (!added) {
            return "Download limit reached (" + viewer.getDownloadedMediaIds().size() + "/" + limit
                    + "). Remove an existing download or upgrade to Cinephile Ultra.";
        }
        StreamQuality quality = resolveEffectiveQuality(viewer, media);
        return "Downloaded: " + ((Downloadable) media).prepareOfflinePackage(quality)
                + " (" + viewer.getDownloadedMediaIds().size() + "/" + limit + " slots used)";
    }

    public String reservePremiereSeat(BaseUser user, LivePremiereEvent premiere) {
        if (premiere.isSeatReserved(user.getUserId())) {
            return "Your seat is already confirmed for \"" + premiere.getTitle() + "\" (" + premiere.getFormattedSchedule() + ").";
        }
        boolean ok = premiere.reserveSeat(user.getUserId());
        if (ok) {
            return "Seat reserved! You're in for \"" + premiere.getTitle() + "\" (" + premiere.getRemainingSeats() + " seats remaining).";
        }
        return "House full! All " + premiere.getSeatCapacity() + " seats are booked.";
    }

    public BoundedWatchHistory<WatchHistoryEntry> getWatchHistory(String userId) {
        return watchHistoryRepository.getUserHistory(userId);
    }

    public List<WatchHistoryEntry> getRecentlyWatchedLru(String userId) {
        return watchHistoryRepository.getRecentlyWatchedLru(userId);
    }
}
