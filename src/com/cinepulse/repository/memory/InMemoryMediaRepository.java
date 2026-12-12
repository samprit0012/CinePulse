package com.cinepulse.repository.memory;

import com.cinepulse.model.media.MediaContent;
import com.cinepulse.repository.MediaRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;

public class InMemoryMediaRepository implements MediaRepository {
    private final Map<String, MediaContent> storage = new HashMap<>();

    @Override
    public void save(MediaContent media) {
        storage.put(media.getMediaId(), media);
    }

    @Override
    public Optional<MediaContent> findById(String mediaId) {
        return Optional.ofNullable(storage.get(mediaId));
    }

    @Override
    public List<MediaContent> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public boolean deleteById(String mediaId) {
        return storage.remove(mediaId) != null;
    }

    @Override
    public TreeSet<MediaContent> findTopRatedCatalog() {
        Comparator<MediaContent> topRatedComparator = (a, b) -> {
            int ratingCmp = Double.compare(b.getAverageRating(), a.getAverageRating());
            if (ratingCmp != 0) {
                return ratingCmp;
            }
            int engCmp = Double.compare(b.calculateEngagementScore(), a.calculateEngagementScore());
            if (engCmp != 0) {
                return engCmp;
            }
            return a.getMediaId().compareTo(b.getMediaId());
        };
        TreeSet<MediaContent> sorted = new TreeSet<>(topRatedComparator);
        sorted.addAll(storage.values());
        return sorted;
    }
}
