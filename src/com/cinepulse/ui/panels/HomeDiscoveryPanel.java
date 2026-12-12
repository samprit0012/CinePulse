package com.cinepulse.ui.panels;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.WatchHistoryEntry;
import com.cinepulse.model.media.MediaContent;
import com.cinepulse.model.user.BaseUser;
import com.cinepulse.model.user.ViewerUser;
import com.cinepulse.service.AuthService;
import com.cinepulse.service.CatalogService;
import com.cinepulse.service.PlaybackService;
import com.cinepulse.strategy.HybridSmartStrategy;
import com.cinepulse.strategy.MoodMatchStrategy;
import com.cinepulse.strategy.RecommendationStrategy;
import com.cinepulse.strategy.TimeFitStrategy;
import com.cinepulse.ui.CinePulseTheme;
import com.cinepulse.ui.components.MediaCard;
import com.cinepulse.ui.components.RoundedPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class HomeDiscoveryPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final AuthService authService;
    private final CatalogService catalogService;
    private final PlaybackService playbackService;
    private final Consumer<MediaContent> onOpenPlayer;

    private MoodTag selectedMood = null;
    private int availableMinutes = 120;
    private boolean topRatedMode = false;
    private boolean watchlistOnly = false;

    private final JTextField searchField;
    private final JSlider timeSlider;
    private final JLabel timeValueLabel;
    private final JPanel moodChipRow;
    private final JPanel cardsGrid;
    private final JLabel statusStripLabel;
    private final JLabel lruHistoryLabel;

    public HomeDiscoveryPanel(
            AuthService authService,
            CatalogService catalogService,
            PlaybackService playbackService,
            Consumer<MediaContent> onOpenPlayer) {
        this.authService = authService;
        this.catalogService = catalogService;
        this.playbackService = playbackService;
        this.onOpenPlayer = onOpenPlayer;

        setLayout(new BorderLayout(14, 14));
        setBackground(CinePulseTheme.BG_DARK);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        RoundedPanel controlBox = new RoundedPanel(16, CinePulseTheme.BG_SURFACE, new BorderLayout(10, 10));
        controlBox.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel topControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        topControls.setOpaque(false);

        JLabel searchLbl = new JLabel("Search:");
        searchLbl.setForeground(CinePulseTheme.TEXT_SECONDARY);
        searchLbl.setFont(CinePulseTheme.FONT_BODY);

        searchField = CinePulseTheme.createTextField(18);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshCatalog();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshCatalog();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshCatalog();
            }
        });

        timeValueLabel = new JLabel("Available Time: 120 mins");
        timeValueLabel.setForeground(CinePulseTheme.ACCENT_TEAL);
        timeValueLabel.setFont(CinePulseTheme.FONT_SUBTITLE);

        timeSlider = new JSlider(20, 210, 120);
        timeSlider.setOpaque(false);
        timeSlider.addChangeListener(e -> {
            availableMinutes = timeSlider.getValue();
            timeValueLabel.setText("Available Time: " + availableMinutes + " mins");
            refreshCatalog();
        });

        RecommendationStrategy[] strategies = {
                new HybridSmartStrategy(),
                new MoodMatchStrategy(),
                new TimeFitStrategy()
        };
        JComboBox<String> strategyBox = CinePulseTheme.createComboBox(new String[]{
                strategies[0].getStrategyName(),
                strategies[1].getStrategyName(),
                strategies[2].getStrategyName()
        });
        strategyBox.addActionListener(e -> {
            int idx = strategyBox.getSelectedIndex();
            if (idx >= 0 && idx < strategies.length) {
                catalogService.setRecommendationStrategy(strategies[idx]);
                refreshCatalog();
            }
        });

        JCheckBox topRatedCheck = new JCheckBox("Top-Rated (TreeSet)");
        topRatedCheck.setOpaque(false);
        topRatedCheck.setForeground(CinePulseTheme.ACCENT_GOLD);
        topRatedCheck.setFont(CinePulseTheme.FONT_BODY);
        topRatedCheck.addActionListener(e -> {
            topRatedMode = topRatedCheck.isSelected();
            refreshCatalog();
        });

        JCheckBox wlCheck = new JCheckBox("My Watchlist");
        wlCheck.setOpaque(false);
        wlCheck.setForeground(CinePulseTheme.TEXT_PRIMARY);
        wlCheck.setFont(CinePulseTheme.FONT_BODY);
        wlCheck.addActionListener(e -> {
            watchlistOnly = wlCheck.isSelected();
            refreshCatalog();
        });

        topControls.add(searchLbl);
        topControls.add(searchField);
        topControls.add(timeValueLabel);
        topControls.add(timeSlider);
        topControls.add(strategyBox);
        topControls.add(topRatedCheck);
        topControls.add(wlCheck);

        moodChipRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        moodChipRow.setOpaque(false);
        rebuildMoodChips();

        controlBox.add(topControls, BorderLayout.NORTH);
        controlBox.add(moodChipRow, BorderLayout.SOUTH);
        add(controlBox, BorderLayout.NORTH);

        cardsGrid = new JPanel(new GridLayout(0, 3, 14, 14));
        cardsGrid.setBackground(CinePulseTheme.BG_DARK);
        cardsGrid.setBorder(new EmptyBorder(6, 4, 12, 4));

        JScrollPane scroll = new JScrollPane(cardsGrid);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(CinePulseTheme.BG_DARK);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);

        RoundedPanel bottomBar = new RoundedPanel(12, CinePulseTheme.BG_SURFACE, new BorderLayout(8, 4));
        bottomBar.setBorder(new EmptyBorder(10, 14, 10, 14));
        statusStripLabel = new JLabel();
        statusStripLabel.setForeground(CinePulseTheme.TEXT_SECONDARY);
        statusStripLabel.setFont(CinePulseTheme.FONT_SMALL);

        lruHistoryLabel = new JLabel();
        lruHistoryLabel.setForeground(CinePulseTheme.ACCENT_TEAL);
        lruHistoryLabel.setFont(CinePulseTheme.FONT_SMALL);

        JPanel bottomStack = new JPanel();
        bottomStack.setOpaque(false);
        bottomStack.setLayout(new BoxLayout(bottomStack, BoxLayout.Y_AXIS));
        bottomStack.add(statusStripLabel);
        bottomStack.add(Box.createVerticalStrut(3));
        bottomStack.add(lruHistoryLabel);
        bottomBar.add(bottomStack, BorderLayout.CENTER);
        add(bottomBar, BorderLayout.SOUTH);
    }

    private void rebuildMoodChips() {
        moodChipRow.removeAll();
        JLabel lbl = new JLabel("Mood Pulse:");
        lbl.setForeground(CinePulseTheme.TEXT_SECONDARY);
        lbl.setFont(CinePulseTheme.FONT_SUBTITLE);
        moodChipRow.add(lbl);

        JButton allBtn = CinePulseTheme.createStyledButton(
                "All Moods",
                selectedMood == null ? CinePulseTheme.ACCENT_CRIMSON : CinePulseTheme.BG_CARD,
                Color.WHITE);
        allBtn.addActionListener(e -> {
            selectedMood = null;
            rebuildMoodChips();
            refreshCatalog();
        });
        moodChipRow.add(allBtn);

        for (MoodTag mood : MoodTag.values()) {
            boolean active = mood == selectedMood;
            JButton chip = CinePulseTheme.createStyledButton(
                    mood.getDisplayName(),
                    active ? Color.decode(mood.getAccentHex()) : CinePulseTheme.BG_CARD,
                    active ? Color.BLACK : CinePulseTheme.TEXT_PRIMARY);
            chip.addActionListener(e -> {
                selectedMood = mood;
                rebuildMoodChips();
                refreshCatalog();
            });
            moodChipRow.add(chip);
        }
        moodChipRow.revalidate();
        moodChipRow.repaint();
    }

    public void refreshCatalog() {
        cardsGrid.removeAll();
        BaseUser user = authService.getCurrentUser();
        ViewerUser viewer = (user instanceof ViewerUser) ? (ViewerUser) user : null;

        List<MediaContent> items;
        if (topRatedMode) {
            items = new ArrayList<>(catalogService.getTopRatedCatalog());
        } else {
            items = catalogService.getAdaptiveRecommendations(selectedMood, availableMinutes, searchField.getText());
        }

        if (watchlistOnly && viewer != null) {
            List<MediaContent> filtered = new ArrayList<>();
            for (MediaContent m : items) {
                if (viewer.isInWatchlist(m.getMediaId())) {
                    filtered.add(m);
                }
            }
            items = filtered;
        }

        for (MediaContent media : items) {
            double score = catalogService.scoreMedia(media, selectedMood, availableMinutes);
            boolean inWl = viewer != null && viewer.isInWatchlist(media.getMediaId());
            cardsGrid.add(new MediaCard(media, score, inWl, onOpenPlayer));
        }

        String moodText = selectedMood == null ? "All Moods" : selectedMood.getDisplayName();
        statusStripLabel.setText("Showing " + items.size() + " titles | Strategy: "
                + catalogService.getActiveStrategy().getStrategyName()
                + " | Mood: " + moodText + " | Window: " + availableMinutes + "m");

        if (user != null) {
            List<WatchHistoryEntry> lru = playbackService.getRecentlyWatchedLru(user.getUserId());
            int boundedCount = playbackService.getWatchHistory(user.getUserId()).size();
            StringBuilder sb = new StringBuilder("LRU Recently Watched (LinkedHashMap): ");
            if (lru.isEmpty()) {
                sb.append("None yet — open any title to start streaming.");
            } else {
                for (int i = 0; i < Math.min(4, lru.size()); i++) {
                    if (i > 0) {
                        sb.append("  •  ");
                    }
                    sb.append(lru.get(i).getMediaTitle()).append(" (").append(lru.get(i).getProgressPercent()).append("%)");
                }
            }
            sb.append("   |   BoundedWatchHistory: ").append(boundedCount).append("/15");
            lruHistoryLabel.setText(sb.toString());
        }

        cardsGrid.revalidate();
        cardsGrid.repaint();
    }
}
