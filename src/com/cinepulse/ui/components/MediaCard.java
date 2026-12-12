package com.cinepulse.ui.components;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.media.MediaContent;
import com.cinepulse.ui.CinePulseTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class MediaCard extends RoundedPanel {
    private static final long serialVersionUID = 1L;

    public MediaCard(MediaContent media, double matchPercent, boolean inWatchlist, Consumer<MediaContent> onOpenPlayer) {
        super(16, CinePulseTheme.BG_CARD, new BorderLayout(8, 8));
        setBorder(new EmptyBorder(12, 14, 12, 14));
        setPreferredSize(new Dimension(290, 205));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel formatBadge = new JLabel(" " + media.getFormatLabel() + " ");
        formatBadge.setOpaque(true);
        formatBadge.setBackground(CinePulseTheme.formatBadgeColor(media.getFormatLabel()));
        formatBadge.setForeground(Color.WHITE);
        formatBadge.setFont(CinePulseTheme.FONT_BADGE);
        formatBadge.setBorder(new EmptyBorder(3, 6, 3, 6));

        JLabel matchBadge = new JLabel(Math.round(matchPercent) + "% Match");
        matchBadge.setForeground(CinePulseTheme.ACCENT_TEAL);
        matchBadge.setFont(CinePulseTheme.FONT_BADGE);

        topRow.add(formatBadge, BorderLayout.WEST);
        topRow.add(matchBadge, BorderLayout.EAST);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(media.getTitle());
        titleLabel.setForeground(CinePulseTheme.TEXT_PRIMARY);
        titleLabel.setFont(CinePulseTheme.FONT_SUBTITLE);

        JLabel metaLabel = new JLabel(media.getGenre() + " • " + media.getReleaseYear() + " • " + media.getFormattedDuration());
        metaLabel.setForeground(CinePulseTheme.TEXT_SECONDARY);
        metaLabel.setFont(CinePulseTheme.FONT_SMALL);

        JLabel ratingLabel = new JLabel("★ " + media.getAverageRating()
                + "   |   Engagement: " + media.calculateEngagementScore()
                + (inWatchlist ? "   |   ✓ Watchlist" : ""));
        ratingLabel.setForeground(CinePulseTheme.ACCENT_GOLD);
        ratingLabel.setFont(CinePulseTheme.FONT_SMALL);

        StringBuilder moods = new StringBuilder();
        for (MoodTag tag : media.getMoodTags()) {
            if (moods.length() > 0) {
                moods.append("  •  ");
            }
            moods.append(tag.getDisplayName());
        }
        JLabel moodLabel = new JLabel(moods.toString());
        moodLabel.setForeground(new Color(165, 180, 252));
        moodLabel.setFont(CinePulseTheme.FONT_SMALL);

        String snippet = media.getSynopsis();
        if (snippet.length() > 86) {
            snippet = snippet.substring(0, 83) + "...";
        }
        JLabel synopsisLabel = new JLabel("<html><body style='width:235px'>" + snippet + "</body></html>");
        synopsisLabel.setForeground(CinePulseTheme.TEXT_SECONDARY);
        synopsisLabel.setFont(CinePulseTheme.FONT_SMALL);

        body.add(titleLabel);
        body.add(Box.createVerticalStrut(4));
        body.add(metaLabel);
        body.add(Box.createVerticalStrut(4));
        body.add(ratingLabel);
        body.add(Box.createVerticalStrut(4));
        body.add(moodLabel);
        body.add(Box.createVerticalStrut(6));
        body.add(synopsisLabel);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        JButton openBtn = CinePulseTheme.createPrimaryButton("Open Player ▶");
        openBtn.addActionListener(e -> onOpenPlayer.accept(media));
        footer.add(openBtn);

        add(topRow, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }
}
