package com.cinepulse.repository;

import com.cinepulse.model.media.MediaContent;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;

public interface MediaRepository {
    void save(MediaContent media);
    Optional<MediaContent> findById(String mediaId);
    List<MediaContent> findAll();
    boolean deleteById(String mediaId);
    TreeSet<MediaContent> findTopRatedCatalog();
}
