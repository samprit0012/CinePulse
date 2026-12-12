package com.cinepulse.repository.memory;

import com.cinepulse.collection.BoundedWatchHistory;
import com.cinepulse.model.WatchHistoryEntry;
import com.cinepulse.repository.WatchHistoryRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemoryWatchHistoryRepository implements WatchHistoryRepository {
    private static final int MAX_HISTORY_PER_USER = 15;
    private static final int LRU_CACHE_LIMIT = 6;

    private final Map<String, BoundedWatchHistory<WatchHistoryEntry>> historyStore = new HashMap<>();
    private final Map<String, LinkedHashMap<String, WatchHistoryEntry>> lruStore = new HashMap<>();

    @Override
    public void recordWatch(String userId, WatchHistoryEntry entry) {
        BoundedWatchHistory<WatchHistoryEntry> history = historyStore.computeIfAbsent(
                userId, k -> new BoundedWatchHistory<>(MAX_HISTORY_PER_USER));
        history.add(entry);

        LinkedHashMap<String, WatchHistoryEntry> lru = lruStore.computeIfAbsent(userId, k ->
                new LinkedHashMap<>(16, 0.75f, true) {
                    private static final long serialVersionUID = 1L;
                    @Override
                    protected boolean removeEldestEntry(Map.Entry<String, WatchHistoryEntry> eldest) {
                        return size() > LRU_CACHE_LIMIT;
                    }
                });
        lru.put(entry.getMediaId(), entry);
    }

    @Override
    public BoundedWatchHistory<WatchHistoryEntry> getUserHistory(String userId) {
        return historyStore.computeIfAbsent(userId, k -> new BoundedWatchHistory<>(MAX_HISTORY_PER_USER));
    }

    @Override
    public List<WatchHistoryEntry> getRecentlyWatchedLru(String userId) {
        LinkedHashMap<String, WatchHistoryEntry> lru = lruStore.get(userId);
        if (lru == null || lru.isEmpty()) {
            return Collections.emptyList();
        }
        List<WatchHistoryEntry> items = new ArrayList<>(lru.values());
        Collections.reverse(items);
        return items;
    }
}
