package com.cinepulse.ui.panels;

import com.cinepulse.model.Review;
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
import com.cinepulse.model.user.ViewerUser;
import com.cinepulse.service.AuthService;
import com.cinepulse.service.CatalogService;
import com.cinepulse.service.PlaybackService;
import com.cinepulse.ui.CinePulseTheme;
import com.cinepulse.ui.components.RoundedPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

public class PlayerSimulatorPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final AuthService authService;
    private final CatalogService catalogService;
    private final PlaybackService playbackService;
    private final Runnable onBackToDiscover;

    private MediaContent currentMedia;
    private StoryNode currentStoryNode;
    private boolean playing = false;
    private int progressPercent = 0;
    private String streamBannerText = "Select a title from Discover to launch the player simulator.";
    private final Timer playbackTimer;

    private final JLabel titleHeader;
    private final JLabel subHeader;
    private final JPanel stageCanvas;
    private final JProgressBar progressBar;
    private final JButton playPauseBtn;
    private final JButton watchlistBtn;
    private final JButton downloadBtn;
    private final JPanel dynamicFeatureContainer;
    private final DefaultListModel<String> reviewsModel;

    public PlayerSimulatorPanel(
            AuthService authService,
            CatalogService catalogService,
            PlaybackService playbackService,
            Runnable onBackToDiscover) {
        this.authService = authService;
        this.catalogService = catalogService;
        this.playbackService = playbackService;
        this.onBackToDiscover = onBackToDiscover;

        setLayout(new BorderLayout(14, 14));
        setBackground(CinePulseTheme.BG_DARK);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel topBar = new JPanel(new BorderLayout(12, 4));
        topBar.setOpaque(false);

        JButton backBtn = CinePulseTheme.createSecondaryButton("← Back to Discover");
        backBtn.addActionListener(e -> {
            stopTimer();
            onBackToDiscover.run();
        });

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleHeader = new JLabel("CinePulse Player Simulator");
        titleHeader.setForeground(CinePulseTheme.TEXT_PRIMARY);
        titleHeader.setFont(CinePulseTheme.FONT_TITLE);
        subHeader = new JLabel("No title loaded");
        subHeader.setForeground(CinePulseTheme.TEXT_SECONDARY);
        subHeader.setFont(CinePulseTheme.FONT_SMALL);
        titleStack.add(titleHeader);
        titleStack.add(subHeader);

        topBar.add(backBtn, BorderLayout.WEST);
        topBar.add(titleStack, BorderLayout.CENTER);
        add(topBar, BorderLayout.NORTH);

        JPanel mainSplit = new JPanel(new BorderLayout(16, 0));
        mainSplit.setOpaque(false);

        JPanel leftPlayer = new JPanel(new BorderLayout(10, 10));
        leftPlayer.setOpaque(false);

        stageCanvas = new JPanel() {
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint bg = new GradientPaint(0, 0, new Color(18, 24, 38), getWidth(), getHeight(), new Color(45, 16, 36));
                g2.setPaint(bg);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.setColor(CinePulseTheme.BORDER_SUBTLE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);

                g2.setColor(CinePulseTheme.TEXT_PRIMARY);
                g2.setFont(new Font("SansSerif", Font.BOLD, 22));
                String centerTitle = currentMedia == null ? "Select a Title to Stream" : currentMedia.getTitle();
                g2.drawString(centerTitle, 24, 52);

                g2.setColor(playing ? CinePulseTheme.ACCENT_TEAL : CinePulseTheme.ACCENT_GOLD);
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.drawString(playing ? "● STREAMING LIVE" : "❚❚ PAUSED / READY", 24, 80);

                g2.setColor(CinePulseTheme.TEXT_SECONDARY);
                g2.setFont(CinePulseTheme.FONT_BODY);
                drawWrappedText(g2, streamBannerText, 24, 114, Math.max(220, getWidth() - 48));

                if (currentMedia != null) {
                    BaseUser u = authService.getCurrentUser();
                    StreamQuality q = playbackService.resolveEffectiveQuality(u, currentMedia);
                    g2.setColor(CinePulseTheme.ACCENT_CRIMSON);
                    g2.fillRoundRect(getWidth() - 160, 22, 138, 28, 10, 10);
                    g2.setColor(Color.WHITE);
                    g2.setFont(CinePulseTheme.FONT_BADGE);
                    g2.drawString(q.getLabel(), getWidth() - 148, 40);
                }
                g2.dispose();
            }
        };
        stageCanvas.setOpaque(false);
        stageCanvas.setPreferredSize(new Dimension(640, 220));

        RoundedPanel transportBar = new RoundedPanel(14, CinePulseTheme.BG_SURFACE, new BorderLayout(8, 8));
        transportBar.setBorder(new EmptyBorder(10, 14, 10, 14));

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setForeground(CinePulseTheme.ACCENT_CRIMSON);
        progressBar.setBackground(CinePulseTheme.BG_INPUT);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);

        playPauseBtn = CinePulseTheme.createPrimaryButton("▶ Play");
        playPauseBtn.addActionListener(e -> togglePlayPause());

        JButton skipIntroBtn = CinePulseTheme.createSecondaryButton("Skip Intro (+15%)");
        skipIntroBtn.addActionListener(e -> advanceProgress(15));

        JButton restartBtn = CinePulseTheme.createSecondaryButton("↺ Restart");
        restartBtn.addActionListener(e -> {
            progressPercent = 0;
            progressBar.setValue(0);
            saveProgress();
            stageCanvas.repaint();
        });

        watchlistBtn = CinePulseTheme.createSecondaryButton("+ Watchlist");
        watchlistBtn.addActionListener(e -> toggleWatchlist());

        downloadBtn = CinePulseTheme.createStyledButton("⬇ Offline Download", CinePulseTheme.ACCENT_TEAL, Color.BLACK);
        downloadBtn.addActionListener(e -> triggerDownload());

        btnRow.add(playPauseBtn);
        btnRow.add(skipIntroBtn);
        btnRow.add(restartBtn);
        btnRow.add(watchlistBtn);
        btnRow.add(downloadBtn);

        transportBar.add(progressBar, BorderLayout.NORTH);
        transportBar.add(btnRow, BorderLayout.SOUTH);

        dynamicFeatureContainer = new RoundedPanel(14, CinePulseTheme.BG_SURFACE, new BorderLayout(10, 10));
        dynamicFeatureContainer.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel stageAndControls = new JPanel(new BorderLayout(10, 10));
        stageAndControls.setOpaque(false);
        stageAndControls.add(stageCanvas, BorderLayout.NORTH);
        stageAndControls.add(transportBar, BorderLayout.SOUTH);

        leftPlayer.add(stageAndControls, BorderLayout.NORTH);
        leftPlayer.add(dynamicFeatureContainer, BorderLayout.CENTER);

        RoundedPanel reviewPanel = new RoundedPanel(14, CinePulseTheme.BG_SURFACE, new BorderLayout(8, 8));
        reviewPanel.setBorder(new EmptyBorder(14, 14, 14, 14));
        reviewPanel.setPreferredSize(new Dimension(310, 480));

        JLabel revHeading = new JLabel("Ratings & Viewer Reviews");
        revHeading.setForeground(CinePulseTheme.TEXT_PRIMARY);
        revHeading.setFont(CinePulseTheme.FONT_SUBTITLE);
        reviewPanel.add(revHeading, BorderLayout.NORTH);

        reviewsModel = new DefaultListModel<>();
        JList<String> reviewList = new JList<>(reviewsModel);
        reviewList.setBackground(CinePulseTheme.BG_INPUT);
        reviewList.setForeground(CinePulseTheme.TEXT_PRIMARY);
        reviewList.setFont(CinePulseTheme.FONT_SMALL);
        reviewPanel.add(new JScrollPane(reviewList), BorderLayout.CENTER);

        JPanel addRevBox = new JPanel();
        addRevBox.setOpaque(false);
        addRevBox.setLayout(new BoxLayout(addRevBox, BoxLayout.Y_AXIS));
        JComboBox<Integer> starsBox = CinePulseTheme.createComboBox(new Integer[]{5, 4, 3, 2, 1});
        JTextField commentField = CinePulseTheme.createTextField(16);
        JButton submitRevBtn = CinePulseTheme.createPrimaryButton("Submit Rating");
        submitRevBtn.addActionListener(e -> {
            if (currentMedia == null || authService.getCurrentUser() == null) {
                return;
            }
            Integer stars = (Integer) starsBox.getSelectedItem();
            String comment = commentField.getText().trim();
            if (comment.isEmpty()) {
                comment = "Rated " + stars + "/5 stars.";
            }
            BaseUser u = authService.getCurrentUser();
            catalogService.addReview(currentMedia, u.getUserId(), u.getDisplayName(), stars == null ? 5 : stars, comment);
            commentField.setText("");
            refreshHeaderAndReviews();
        });

        addRevBox.add(new JLabel("Stars (1-5):") {{
            setForeground(CinePulseTheme.TEXT_SECONDARY);
        }});
        addRevBox.add(starsBox);
        addRevBox.add(Box.createVerticalStrut(6));
        addRevBox.add(commentField);
        addRevBox.add(Box.createVerticalStrut(6));
        addRevBox.add(submitRevBtn);
        reviewPanel.add(addRevBox, BorderLayout.SOUTH);

        mainSplit.add(leftPlayer, BorderLayout.CENTER);
        mainSplit.add(reviewPanel, BorderLayout.EAST);
        add(mainSplit, BorderLayout.CENTER);

        playbackTimer = new Timer(700, e -> {
            if (progressPercent < 100) {
                advanceProgress(2);
            } else {
                stopTimer();
            }
        });
    }

    public void loadMedia(MediaContent media) {
        stopTimer();
        this.currentMedia = media;
        BaseUser u = authService.getCurrentUser();
        if (u instanceof ViewerUser) {
            this.progressPercent = ((ViewerUser) u).getPlaybackProgress(media.getMediaId());
        } else {
            this.progressPercent = 0;
        }
        progressBar.setValue(progressPercent);
        streamBannerText = playbackService.startPlaybackSession(u, media, progressPercent);

        if (media instanceof InteractiveFilm) {
            this.currentStoryNode = ((InteractiveFilm) media).getRootNode();
        } else {
            this.currentStoryNode = null;
        }

        refreshHeaderAndReviews();
        rebuildDynamicFeaturePanel();
        stageCanvas.repaint();
    }

    private void refreshHeaderAndReviews() {
        if (currentMedia == null) {
            return;
        }
        titleHeader.setText(currentMedia.getTitle() + "  [" + currentMedia.getFormatLabel() + "]");
        subHeader.setText(currentMedia.getGenre() + " • " + currentMedia.getReleaseYear()
                + " • ★ " + currentMedia.getAverageRating()
                + " • Views: " + currentMedia.getTotalViews()
                + " • Engagement: " + currentMedia.calculateEngagementScore());

        BaseUser u = authService.getCurrentUser();
        if (u instanceof ViewerUser) {
            boolean inWl = ((ViewerUser) u).isInWatchlist(currentMedia.getMediaId());
            watchlistBtn.setText(inWl ? "✓ In Watchlist" : "+ Watchlist");
        }

        reviewsModel.clear();
        for (Review r : currentMedia.getReviews()) {
            reviewsModel.addElement("★" + r.getStars() + " " + r.getAuthorName() + " (" + r.getFormattedTimestamp() + "): " + r.getComment());
        }
        if (reviewsModel.isEmpty()) {
            reviewsModel.addElement("No reviews yet. Be the first to rate!");
        }
    }

    private void rebuildDynamicFeaturePanel() {
        dynamicFeatureContainer.removeAll();
        if (currentMedia == null) {
            dynamicFeatureContainer.revalidate();
            dynamicFeatureContainer.repaint();
            return;
        }

        if (currentMedia instanceof InteractiveFilm) {
            InteractiveFilm film = (InteractiveFilm) currentMedia;
            JLabel hdr = new JLabel("Interactive Branching Engine — " + film.getTotalEndings() + " Unlockable Endings");
            hdr.setForeground(CinePulseTheme.ACCENT_VIOLET);
            hdr.setFont(CinePulseTheme.FONT_SUBTITLE);

            JPanel storyBody = new JPanel();
            storyBody.setOpaque(false);
            storyBody.setLayout(new BoxLayout(storyBody, BoxLayout.Y_AXIS));

            if (currentStoryNode != null) {
                JLabel sceneLbl = new JLabel(currentStoryNode.getSceneTitle());
                sceneLbl.setForeground(CinePulseTheme.TEXT_PRIMARY);
                sceneLbl.setFont(CinePulseTheme.FONT_SUBTITLE);

                JTextArea narrative = new JTextArea(currentStoryNode.getNarrativeText());
                narrative.setEditable(false);
                narrative.setLineWrap(true);
                narrative.setWrapStyleWord(true);
                narrative.setOpaque(false);
                narrative.setForeground(CinePulseTheme.TEXT_SECONDARY);
                narrative.setFont(CinePulseTheme.FONT_BODY);

                storyBody.add(sceneLbl);
                storyBody.add(Box.createVerticalStrut(6));
                storyBody.add(narrative);
                storyBody.add(Box.createVerticalStrut(10));

                JPanel choicesRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
                choicesRow.setOpaque(false);
                if (currentStoryNode.isEndingNode()) {
                    JButton resetBtn = CinePulseTheme.createStyledButton("↺ Replay Another Branch", CinePulseTheme.ACCENT_VIOLET, Color.WHITE);
                    resetBtn.addActionListener(e -> {
                        currentStoryNode = film.getRootNode();
                        progressPercent = 10;
                        progressBar.setValue(progressPercent);
                        rebuildDynamicFeaturePanel();
                    });
                    choicesRow.add(resetBtn);
                } else {
                    for (StoryChoice choice : currentStoryNode.getChoices()) {
                        JButton cBtn = CinePulseTheme.createStyledButton(
                                choice.getLabel() + " (" + choice.getImpactNote() + ")",
                                CinePulseTheme.ACCENT_VIOLET,
                                Color.WHITE);
                        cBtn.addActionListener(e -> {
                            StoryNode next = film.getNode(choice.getNextNodeId());
                            if (next != null) {
                                currentStoryNode = next;
                                advanceProgress(35);
                                streamBannerText = "Branch Chosen: " + choice.getLabel() + " → " + next.getSceneTitle();
                                rebuildDynamicFeaturePanel();
                                stageCanvas.repaint();
                            }
                        });
                        choicesRow.add(cBtn);
                    }
                }
                storyBody.add(choicesRow);
            }
            dynamicFeatureContainer.add(hdr, BorderLayout.NORTH);
            dynamicFeatureContainer.add(storyBody, BorderLayout.CENTER);
        } else if (currentMedia instanceof WebSeries) {
            WebSeries series = (WebSeries) currentMedia;
            JLabel hdr = new JLabel("Series Episode Selector & Binge Calculator — " + series.getBingeTimeFormatted());
            hdr.setForeground(CinePulseTheme.ACCENT_BLUE);
            hdr.setFont(CinePulseTheme.FONT_SUBTITLE);

            JPanel box = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
            box.setOpaque(false);
            Episode[] eps = series.getEpisodes().toArray(new Episode[0]);
            JComboBox<Episode> epBox = CinePulseTheme.createComboBox(eps);
            JLabel epSummary = new JLabel(eps.length > 0 ? eps[0].getSummary() : "");
            epSummary.setForeground(CinePulseTheme.TEXT_SECONDARY);
            epSummary.setFont(CinePulseTheme.FONT_BODY);

            epBox.addActionListener(e -> {
                Episode ep = (Episode) epBox.getSelectedItem();
                if (ep != null) {
                    epSummary.setText(ep.getSummary());
                    streamBannerText = "Playing " + ep.toString() + " — " + ep.getSummary();
                    progressPercent = 5;
                    progressBar.setValue(progressPercent);
                    stageCanvas.repaint();
                }
            });

            box.add(epBox);
            box.add(epSummary);
            dynamicFeatureContainer.add(hdr, BorderLayout.NORTH);
            dynamicFeatureContainer.add(box, BorderLayout.CENTER);
        } else if (currentMedia instanceof LivePremiereEvent) {
            LivePremiereEvent live = (LivePremiereEvent) currentMedia;
            JLabel hdr = new JLabel("Live Premiere Co-Viewing Slot • " + live.getFormattedSchedule());
            hdr.setForeground(CinePulseTheme.ACCENT_CRIMSON);
            hdr.setFont(CinePulseTheme.FONT_SUBTITLE);

            JPanel box = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
            box.setOpaque(false);
            JLabel seatInfo = new JLabel("Host: " + live.getHostDirector()
                    + "   |   Reserved: " + live.getReservedCount() + "/" + live.getSeatCapacity()
                    + "   |   Urgency Bonus: +" + Math.round(live.getPremiereUrgencyBonus()));
            seatInfo.setForeground(CinePulseTheme.TEXT_PRIMARY);
            seatInfo.setFont(CinePulseTheme.FONT_BODY);

            JButton reserveBtn = CinePulseTheme.createPrimaryButton("Reserve Live Seat");
            reserveBtn.addActionListener(e -> {
                String msg = playbackService.reservePremiereSeat(authService.getCurrentUser(), live);
                JOptionPane.showMessageDialog(this, msg, "Live Premiere Reservation", JOptionPane.INFORMATION_MESSAGE);
                rebuildDynamicFeaturePanel();
            });

            box.add(seatInfo);
            box.add(reserveBtn);
            dynamicFeatureContainer.add(hdr, BorderLayout.NORTH);
            dynamicFeatureContainer.add(box, BorderLayout.CENTER);
        } else if (currentMedia instanceof Movie) {
            Movie movie = (Movie) currentMedia;
            JLabel hdr = new JLabel("Feature Film Details • Directed by " + movie.getDirector());
            hdr.setForeground(CinePulseTheme.ACCENT_TEAL);
            hdr.setFont(CinePulseTheme.FONT_SUBTITLE);

            JLabel desc = new JLabel("<html><body style='width:560px'>" + movie.getSynopsis()
                    + "<br/><br/>Estimated Base Offline Size: " + Math.round(movie.getDownloadSizeMb()) + " MB</body></html>");
            desc.setForeground(CinePulseTheme.TEXT_SECONDARY);
            desc.setFont(CinePulseTheme.FONT_BODY);

            dynamicFeatureContainer.add(hdr, BorderLayout.NORTH);
            dynamicFeatureContainer.add(desc, BorderLayout.CENTER);
        }

        dynamicFeatureContainer.revalidate();
        dynamicFeatureContainer.repaint();
    }

    private void togglePlayPause() {
        if (currentMedia == null) {
            return;
        }
        playing = !playing;
        if (playing) {
            playPauseBtn.setText("❚❚ Pause");
            playbackTimer.start();
        } else {
            playPauseBtn.setText("▶ Play");
            playbackTimer.stop();
        }
        stageCanvas.repaint();
    }

    private void stopTimer() {
        playing = false;
        playbackTimer.stop();
        playPauseBtn.setText("▶ Play");
    }

    private void advanceProgress(int delta) {
        progressPercent = Math.min(100, progressPercent + delta);
        progressBar.setValue(progressPercent);
        saveProgress();
        stageCanvas.repaint();
    }

    private void saveProgress() {
        BaseUser u = authService.getCurrentUser();
        if (u instanceof ViewerUser && currentMedia != null) {
            ((ViewerUser) u).updatePlaybackProgress(currentMedia.getMediaId(), progressPercent);
        }
    }

    private void toggleWatchlist() {
        BaseUser u = authService.getCurrentUser();
        if (!(u instanceof ViewerUser) || currentMedia == null) {
            JOptionPane.showMessageDialog(this, "Switch to a Viewer account to use personal watchlists.");
            return;
        }
        boolean added = ((ViewerUser) u).toggleWatchlist(currentMedia.getMediaId());
        watchlistBtn.setText(added ? "✓ In Watchlist" : "+ Watchlist");
    }

    private void triggerDownload() {
        if (currentMedia == null || authService.getCurrentUser() == null) {
            return;
        }
        String result = playbackService.requestOfflineDownload(authService.getCurrentUser(), currentMedia);
        JOptionPane.showMessageDialog(this, result, "Offline Download Engine", JOptionPane.INFORMATION_MESSAGE);
    }

    private void drawWrappedText(Graphics2D g2, String text, int x, int y, int maxWidth) {
        if (text == null) {
            return;
        }
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int currY = y;
        for (String w : words) {
            String test = line.length() == 0 ? w : line + " " + w;
            if (g2.getFontMetrics().stringWidth(test) > maxWidth) {
                g2.drawString(line.toString(), x, currY);
                currY += 18;
                line = new StringBuilder(w);
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) {
            g2.drawString(line.toString(), x, currY);
        }
    }
}
