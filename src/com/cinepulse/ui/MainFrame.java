package com.cinepulse.ui;

import com.cinepulse.model.media.MediaContent;
import com.cinepulse.model.user.BaseUser;
import com.cinepulse.service.AnalyticsService;
import com.cinepulse.service.AuthService;
import com.cinepulse.service.CatalogService;
import com.cinepulse.service.PlaybackService;
import com.cinepulse.service.WatchPartyService;
import com.cinepulse.ui.panels.AdminAnalyticsPanel;
import com.cinepulse.ui.panels.HomeDiscoveryPanel;
import com.cinepulse.ui.panels.LoginPanel;
import com.cinepulse.ui.panels.PlayerSimulatorPanel;
import com.cinepulse.ui.panels.WatchPartyPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final String CARD_LOGIN = "LOGIN";
    private static final String CARD_HOME = "HOME";
    private static final String CARD_PLAYER = "PLAYER";
    private static final String CARD_PARTY = "PARTY";
    private static final String CARD_ADMIN = "ADMIN";

    private final AuthService authService;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContainer = new JPanel(cardLayout);
    private final JPanel navBar = new JPanel(new BorderLayout());
    private final JLabel userBadgeLabel = new JLabel();

    private final LoginPanel loginPanel;
    private final HomeDiscoveryPanel homePanel;
    private final PlayerSimulatorPanel playerPanel;
    private final WatchPartyPanel watchPartyPanel;
    private final AdminAnalyticsPanel adminPanel;

    public MainFrame(
            AuthService authService,
            CatalogService catalogService,
            PlaybackService playbackService,
            WatchPartyService watchPartyService,
            AnalyticsService analyticsService) {
        super("CinePulse — Adaptive Mood-Driven OTT & Watch-Party System");
        this.authService = authService;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new java.awt.Dimension(1020, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(CinePulseTheme.BG_DARK);
        setLayout(new BorderLayout());

        loginPanel = new LoginPanel(authService, this::onUserAuthenticated);
        homePanel = new HomeDiscoveryPanel(authService, catalogService, playbackService, this::openMediaInPlayer);
        playerPanel = new PlayerSimulatorPanel(authService, catalogService, playbackService, () -> showScreen(CARD_HOME));
        watchPartyPanel = new WatchPartyPanel(authService, catalogService, watchPartyService);
        adminPanel = new AdminAnalyticsPanel(authService, catalogService, analyticsService, () -> {
            homePanel.refreshCatalog();
            watchPartyPanel.refreshAllRooms();
        });

        buildNavBar();
        navBar.setVisible(false);

        mainContainer.setBackground(CinePulseTheme.BG_DARK);
        mainContainer.add(loginPanel, CARD_LOGIN);
        mainContainer.add(homePanel, CARD_HOME);
        mainContainer.add(playerPanel, CARD_PLAYER);
        mainContainer.add(watchPartyPanel, CARD_PARTY);
        mainContainer.add(adminPanel, CARD_ADMIN);

        add(navBar, BorderLayout.NORTH);
        add(mainContainer, BorderLayout.CENTER);
        cardLayout.show(mainContainer, CARD_LOGIN);
    }

    private void buildNavBar() {
        navBar.setBackground(CinePulseTheme.BG_SURFACE);
        navBar.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel brand = new JLabel("CINEPULSE");
        brand.setForeground(CinePulseTheme.ACCENT_CRIMSON);
        brand.setFont(CinePulseTheme.FONT_BRAND);

        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        navButtons.setOpaque(false);

        JButton discoverBtn = CinePulseTheme.createSecondaryButton("Discover & Mood");
        discoverBtn.addActionListener(e -> showScreen(CARD_HOME));

        JButton playerBtn = CinePulseTheme.createSecondaryButton("Player Simulator");
        playerBtn.addActionListener(e -> showScreen(CARD_PLAYER));

        JButton partyBtn = CinePulseTheme.createSecondaryButton("Watch-Party Hub");
        partyBtn.addActionListener(e -> showScreen(CARD_PARTY));

        JButton adminBtn = CinePulseTheme.createStyledButton("Admin Analytics", CinePulseTheme.ACCENT_GOLD, Color.BLACK);
        adminBtn.addActionListener(e -> showScreen(CARD_ADMIN));

        navButtons.add(discoverBtn);
        navButtons.add(playerBtn);
        navButtons.add(partyBtn);
        navButtons.add(adminBtn);

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightBox.setOpaque(false);
        userBadgeLabel.setForeground(CinePulseTheme.TEXT_PRIMARY);
        userBadgeLabel.setFont(CinePulseTheme.FONT_SMALL);

        JButton switchBtn = CinePulseTheme.createPrimaryButton("Switch Profile");
        switchBtn.addActionListener(e -> {
            authService.logout();
            navBar.setVisible(false);
            loginPanel.refreshProfileCards();
            cardLayout.show(mainContainer, CARD_LOGIN);
        });

        rightBox.add(userBadgeLabel);
        rightBox.add(switchBtn);

        navBar.add(brand, BorderLayout.WEST);
        navBar.add(navButtons, BorderLayout.CENTER);
        navBar.add(rightBox, BorderLayout.EAST);
    }

    private void onUserAuthenticated(BaseUser user) {
        userBadgeLabel.setText(user.getDisplayName() + " • " + user.getRoleLabel());
        navBar.setVisible(true);
        if (user.canAccessAdminPanel()) {
            showScreen(CARD_ADMIN);
        } else {
            showScreen(CARD_HOME);
        }
    }

    private void openMediaInPlayer(MediaContent media) {
        playerPanel.loadMedia(media);
        cardLayout.show(mainContainer, CARD_PLAYER);
    }

    private void showScreen(String cardName) {
        if (CARD_HOME.equals(cardName)) {
            homePanel.refreshCatalog();
        } else if (CARD_PARTY.equals(cardName)) {
            watchPartyPanel.refreshAllRooms();
        } else if (CARD_ADMIN.equals(cardName)) {
            adminPanel.refreshAnalytics();
        }
        cardLayout.show(mainContainer, cardName);
    }
}
