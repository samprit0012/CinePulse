package com.cinepulse.ui.panels;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.StreamQuality;
import com.cinepulse.model.media.Episode;
import com.cinepulse.model.media.InteractiveFilm;
import com.cinepulse.model.media.LivePremiereEvent;
import com.cinepulse.model.media.MediaContent;
import com.cinepulse.model.media.Movie;
import com.cinepulse.model.media.StoryChoice;
import com.cinepulse.model.media.StoryNode;
import com.cinepulse.model.media.WebSeries;
import com.cinepulse.model.user.BaseUser;
import com.cinepulse.service.AnalyticsService;
import com.cinepulse.service.AuthService;
import com.cinepulse.service.CatalogService;
import com.cinepulse.ui.CinePulseTheme;
import com.cinepulse.ui.components.AnalyticsChartPanel;
import com.cinepulse.ui.components.RoundedPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class AdminAnalyticsPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final AuthService authService;
    private final CatalogService catalogService;
    private final AnalyticsService analyticsService;
    private final Runnable onCatalogMutated;

    private final JLabel kpiCatalog = new JLabel("0");
    private final JLabel kpiRating = new JLabel("0.0");
    private final JLabel kpiParties = new JLabel("0");
    private final JLabel kpiRevenue = new JLabel("₹0");
    private final JLabel tierSummaryLabel = new JLabel("");
    private final AnalyticsChartPanel moodChart = new AnalyticsChartPanel("Mood Engagement Score Index");
    private final DefaultTableModel tableModel;
    private final JTable catalogTable;

    public AdminAnalyticsPanel(
            AuthService authService,
            CatalogService catalogService,
            AnalyticsService analyticsService,
            Runnable onCatalogMutated) {
        this.authService = authService;
        this.catalogService = catalogService;
        this.analyticsService = analyticsService;
        this.onCatalogMutated = onCatalogMutated;

        setLayout(new BorderLayout(14, 14));
        setBackground(CinePulseTheme.BG_DARK);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(buildKpiCard("Catalog Titles", kpiCatalog, CinePulseTheme.ACCENT_BLUE));
        kpiRow.add(buildKpiCard("Avg Catalog Rating", kpiRating, CinePulseTheme.ACCENT_GOLD));
        kpiRow.add(buildKpiCard("Active Watch Parties", kpiParties, CinePulseTheme.ACCENT_VIOLET));
        kpiRow.add(buildKpiCard("Simulated Monthly Rev", kpiRevenue, CinePulseTheme.ACCENT_TEAL));
        add(kpiRow, BorderLayout.NORTH);

        JPanel middle = new JPanel(new GridLayout(1, 2, 16, 0));
        middle.setOpaque(false);

        JPanel chartSide = new JPanel(new BorderLayout(10, 10));
        chartSide.setOpaque(false);
        chartSide.add(moodChart, BorderLayout.CENTER);

        RoundedPanel tierBox = new RoundedPanel(14, CinePulseTheme.BG_SURFACE, new BorderLayout());
        tierBox.setBorder(new EmptyBorder(10, 14, 10, 14));
        tierSummaryLabel.setForeground(CinePulseTheme.TEXT_SECONDARY);
        tierSummaryLabel.setFont(CinePulseTheme.FONT_BODY);
        tierBox.add(tierSummaryLabel, BorderLayout.CENTER);
        chartSide.add(tierBox, BorderLayout.SOUTH);

        RoundedPanel managerBox = new RoundedPanel(16, CinePulseTheme.BG_SURFACE, new BorderLayout(10, 10));
        managerBox.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel mgrHeader = new JPanel(new BorderLayout());
        mgrHeader.setOpaque(false);
        JLabel mgrTitle = new JLabel("Dynamic Catalog Manager");
        mgrTitle.setForeground(CinePulseTheme.TEXT_PRIMARY);
        mgrTitle.setFont(CinePulseTheme.FONT_SUBTITLE);

        JPanel mgrBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        mgrBtns.setOpaque(false);
        JButton addBtn = CinePulseTheme.createStyledButton("+ Add Title", CinePulseTheme.ACCENT_TEAL, Color.BLACK);
        addBtn.addActionListener(e -> openAddTitleDialog());

        JButton editBtn = CinePulseTheme.createSecondaryButton("Edit Title");
        editBtn.addActionListener(e -> editSelectedTitle());

        JButton delBtn = CinePulseTheme.createPrimaryButton("Remove");
        delBtn.addActionListener(e -> deleteSelectedTitle());

        mgrBtns.add(addBtn);
        mgrBtns.add(editBtn);
        mgrBtns.add(delBtn);

        mgrHeader.add(mgrTitle, BorderLayout.WEST);
        mgrHeader.add(mgrBtns, BorderLayout.EAST);

        tableModel = new DefaultTableModel(new String[]{"ID", "Title", "Format", "Genre", "Duration", "Rating"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        catalogTable = new JTable(tableModel);
        catalogTable.setBackground(CinePulseTheme.BG_INPUT);
        catalogTable.setForeground(CinePulseTheme.TEXT_PRIMARY);
        catalogTable.setGridColor(CinePulseTheme.BORDER_SUBTLE);
        catalogTable.setRowHeight(26);
        catalogTable.setFont(CinePulseTheme.FONT_SMALL);

        managerBox.add(mgrHeader, BorderLayout.NORTH);
        managerBox.add(new JScrollPane(catalogTable), BorderLayout.CENTER);

        middle.add(chartSide);
        middle.add(managerBox);
        add(middle, BorderLayout.CENTER);
    }

    private RoundedPanel buildKpiCard(String label, JLabel valueLbl, Color accent) {
        RoundedPanel card = new RoundedPanel(14, CinePulseTheme.BG_SURFACE, new BorderLayout(4, 4));
        card.setBorder(new EmptyBorder(12, 16, 12, 16));
        JLabel lbl = new JLabel(label);
        lbl.setForeground(CinePulseTheme.TEXT_SECONDARY);
        lbl.setFont(CinePulseTheme.FONT_SMALL);
        valueLbl.setForeground(accent);
        valueLbl.setFont(CinePulseTheme.FONT_BRAND);
        card.add(lbl, BorderLayout.NORTH);
        card.add(valueLbl, BorderLayout.CENTER);
        return card;
    }

    public void refreshAnalytics() {
        kpiCatalog.setText(String.valueOf(analyticsService.getTotalCatalogCount()));
        kpiRating.setText("★ " + analyticsService.calculateAverageCatalogRating());
        kpiParties.setText(String.valueOf(analyticsService.getActiveWatchPartyCount()));
        kpiRevenue.setText("₹" + Math.round(analyticsService.calculateMonthlyRecurringRevenueInr()) + "/mo");

        moodChart.setChartData("Mood Engagement Score Index (Graphics2D)", analyticsService.getMoodEngagementCounts());

        StringBuilder sb = new StringBuilder("<html><b>Format Mix:</b> ");
        for (Map.Entry<String, Integer> e : analyticsService.getFormatBreakdown().entrySet()) {
            sb.append(e.getKey()).append(": ").append(e.getValue()).append("   ");
        }
        sb.append("<br/><b>Subscription Tiers:</b> ");
        for (Map.Entry<String, Integer> e : analyticsService.getSubscriptionTierCounts().entrySet()) {
            sb.append(e.getKey()).append(": ").append(e.getValue()).append("   ");
        }
        sb.append("</html>");
        tierSummaryLabel.setText(sb.toString());

        tableModel.setRowCount(0);
        for (MediaContent m : catalogService.getAllMedia()) {
            tableModel.addRow(new Object[]{
                    m.getMediaId(),
                    m.getTitle(),
                    m.getFormatLabel(),
                    m.getGenre(),
                    m.getFormattedDuration(),
                    m.getAverageRating()
            });
        }
    }

    private boolean ensureAdminAccess() {
        BaseUser u = authService.getCurrentUser();
        if (u == null || !u.canAccessAdminPanel()) {
            JOptionPane.showMessageDialog(this, "Admin privileges required. Switch to Admin Meera Nair to modify the catalog.",
                    "Access Denied", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void openAddTitleDialog() {
        if (!ensureAdminAccess()) {
            return;
        }
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JTextField titleF = new JTextField(18);
        JComboBox<String> formatBox = new JComboBox<>(new String[]{"MOVIE", "SERIES", "INTERACTIVE", "LIVE PREMIERE"});
        JTextField genreF = new JTextField("Sci-Fi Thriller", 18);
        JTextField durationF = new JTextField("95", 8);
        JComboBox<MoodTag> moodBox = new JComboBox<>(MoodTag.values());
        JTextField synopsisF = new JTextField("Original CinePulse premiere title.", 22);

        form.add(new JLabel("Title:"));
        form.add(titleF);
        form.add(new JLabel("Format:"));
        form.add(formatBox);
        form.add(new JLabel("Genre:"));
        form.add(genreF);
        form.add(new JLabel("Duration (mins):"));
        form.add(durationF);
        form.add(new JLabel("Primary Mood:"));
        form.add(moodBox);
        form.add(new JLabel("Synopsis:"));
        form.add(synopsisF);

        int res = JOptionPane.showConfirmDialog(this, form, "Add New Media Content", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        String title = titleF.getText().trim();
        if (title.isEmpty()) {
            return;
        }
        int dur = 90;
        try {
            dur = Math.max(10, Integer.parseInt(durationF.getText().trim()));
        } catch (NumberFormatException ignored) {
        }
        String id = "MED-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        String format = (String) formatBox.getSelectedItem();
        MoodTag mood = (MoodTag) moodBox.getSelectedItem();
        MediaContent created;

        if ("SERIES".equals(format)) {
            created = new WebSeries(id, title, genreF.getText().trim(), synopsisF.getText().trim(), 2026,
                    4.5, 5000, StreamQuality.UHD_4K, Set.of(mood), 1,
                    List.of(new Episode("EP-" + id + "-1", 1, 1, "Pilot", dur, "Series premiere episode.")));
        } else if ("INTERACTIVE".equals(format)) {
            Map<String, StoryNode> g = new HashMap<>();
            g.put("S1", new StoryNode("S1", "Opening Choice", "Decide your path in " + title + ".", false,
                    List.of(new StoryChoice("Take the Risk", "E1", "Bold Outcome"),
                            new StoryChoice("Play it Safe", "E2", "Calm Outcome"))));
            g.put("E1", new StoryNode("E1", "Ending A", "Bold move paid off!", true, List.of()));
            g.put("E2", new StoryNode("E2", "Ending B", "Safe route revealed a hidden clue!", true, List.of()));
            created = new InteractiveFilm(id, title, genreF.getText().trim(), synopsisF.getText().trim(), 2026,
                    dur, 4.6, 4200, StreamQuality.UHD_4K, Set.of(mood), "S1", g, 2);
        } else if ("LIVE PREMIERE".equals(format)) {
            created = new LivePremiereEvent(id, title, genreF.getText().trim(), synopsisF.getText().trim(), 2026,
                    dur, 4.7, 2500, StreamQuality.UHD_4K, Set.of(mood),
                    LocalDateTime.now().plusHours(4), "CinePulse Live Host", 100, Set.of());
        } else {
            created = new Movie(id, title, genreF.getText().trim(), synopsisF.getText().trim(), 2026,
                    dur, 4.5, 6500, StreamQuality.UHD_4K, Set.of(mood), "CinePulse Studios", 1800.0);
        }

        catalogService.saveMedia(created);
        refreshAnalytics();
        onCatalogMutated.run();
    }

    private void editSelectedTitle() {
        if (!ensureAdminAccess()) {
            return;
        }
        int row = catalogTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a title from the table first.");
            return;
        }
        String mediaId = (String) tableModel.getValueAt(row, 0);
        catalogService.findById(mediaId).ifPresent(media -> {
            String newTitle = JOptionPane.showInputDialog(this, "Update Title:", media.getTitle());
            if (newTitle != null && !newTitle.trim().isEmpty()) {
                media.setTitle(newTitle.trim());
                catalogService.saveMedia(media);
                refreshAnalytics();
                onCatalogMutated.run();
            }
        });
    }

    private void deleteSelectedTitle() {
        if (!ensureAdminAccess()) {
            return;
        }
        int row = catalogTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a title to remove.");
            return;
        }
        String mediaId = (String) tableModel.getValueAt(row, 0);
        catalogService.deleteMedia(mediaId);
        refreshAnalytics();
        onCatalogMutated.run();
    }
}
