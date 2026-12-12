package com.cinepulse.config;

import com.cinepulse.repository.MediaRepository;
import com.cinepulse.repository.UserRepository;
import com.cinepulse.repository.WatchHistoryRepository;
import com.cinepulse.repository.WatchPartyRepository;
import com.cinepulse.repository.memory.InMemoryMediaRepository;
import com.cinepulse.repository.memory.InMemoryUserRepository;
import com.cinepulse.repository.memory.InMemoryWatchHistoryRepository;
import com.cinepulse.repository.memory.InMemoryWatchPartyRepository;

public class RepositoryFactory {
    private final DataSourceType dataSourceType;
    private final MediaRepository mediaRepository;
    private final UserRepository userRepository;
    private final WatchHistoryRepository watchHistoryRepository;
    private final WatchPartyRepository watchPartyRepository;

    public RepositoryFactory(DataSourceType dataSourceType) {
        this.dataSourceType = dataSourceType;
        if (dataSourceType == DataSourceType.IN_MEMORY) {
            this.mediaRepository = new InMemoryMediaRepository();
            this.userRepository = new InMemoryUserRepository();
            this.watchHistoryRepository = new InMemoryWatchHistoryRepository();
            this.watchPartyRepository = new InMemoryWatchPartyRepository();
        } else {
            throw new UnsupportedOperationException(
                    "JDBC_SQL backend is scheduled for Phase 2 integration. Configure DataSourceType.IN_MEMORY for Phase 1.");
        }
    }

    public DataSourceType getDataSourceType() {
        return dataSourceType;
    }

    public MediaRepository getMediaRepository() {
        return mediaRepository;
    }

    public UserRepository getUserRepository() {
        return userRepository;
    }

    public WatchHistoryRepository getWatchHistoryRepository() {
        return watchHistoryRepository;
    }

    public WatchPartyRepository getWatchPartyRepository() {
        return watchPartyRepository;
    }
}
