package com.cinepulse;

import com.cinepulse.config.DataSourceType;
import com.cinepulse.config.RepositoryFactory;
import com.cinepulse.config.SampleDataSeeder;
import com.cinepulse.service.AnalyticsService;
import com.cinepulse.service.AuthService;
import com.cinepulse.service.CatalogService;
import com.cinepulse.service.PlaybackService;
import com.cinepulse.service.WatchPartyService;
import com.cinepulse.ui.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        RepositoryFactory factory = new RepositoryFactory(DataSourceType.IN_MEMORY);

        AuthService authService = new AuthService(factory.getUserRepository());
        CatalogService catalogService = new CatalogService(factory.getMediaRepository());
        PlaybackService playbackService = new PlaybackService(factory.getWatchHistoryRepository());
        WatchPartyService watchPartyService = new WatchPartyService(factory.getWatchPartyRepository());
        AnalyticsService analyticsService = new AnalyticsService(
                factory.getMediaRepository(),
                factory.getUserRepository(),
                factory.getWatchPartyRepository());

        SampleDataSeeder.seed(factory, watchPartyService);

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            MainFrame frame = new MainFrame(
                    authService,
                    catalogService,
                    playbackService,
                    watchPartyService,
                    analyticsService);
            frame.setVisible(true);
        });
    }
}
