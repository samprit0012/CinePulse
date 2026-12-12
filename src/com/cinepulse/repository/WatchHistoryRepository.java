package com.cinepulse.repository;

import com.cinepulse.collection.BoundedWatchHistory;
import com.cinepulse.model.WatchHistoryEntry;
import java.util.List;

public interface WatchHistoryRepository {
    void recordWatch(String userId, WatchHistoryEntry entry);
    BoundedWatchHistory<WatchHistoryEntry> getUserHistory(String userId);
    List<WatchHistoryEntry> getRecentlyWatchedLru(String userId);
}
