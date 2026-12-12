package com.cinepulse.ui.panels;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.media.MediaContent;
import com.cinepulse.model.party.ChatMessage;
import com.cinepulse.model.party.QueuedTitle;
import com.cinepulse.model.party.WatchParty;
import com.cinepulse.model.user.BaseUser;
import com.cinepulse.service.AuthService;
import com.cinepulse.service.CatalogService;
import com.cinepulse.service.WatchPartyService;
import com.cinepulse.ui.CinePulseTheme;
import com.cinepulse.ui.components.RoundedPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;

public class WatchPartyPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final AuthService authService;
    private final CatalogService catalogService;
    private final WatchPartyService watchPartyService;

    private final DefaultListModel<WatchParty> roomsModel = new DefaultListModel<>();
    private final JList<WatchParty> roomsList = new JList<>(roomsModel);
    private final DefaultListModel<String> participantsModel = new DefaultListModel<>();
    private final DefaultListModel<String> queueModel = new DefaultListModel<>();
    private final JTextArea chatArea = new JTextArea();
    private final JLabel activeRoomTitle = new JLabel("Select a Watch-Party Room");
    private final JLabel nowPlayingLabel = new JLabel("");
    private final JComboBox<MediaContent> enqueueMediaBox = new JComboBox<>();
    private final JComboBox<MediaContent> hostMediaBox = new JComboBox<>();

    private WatchParty selectedParty;

    public WatchPartyPanel(AuthService authService, CatalogService catalogService, WatchPartyService watchPartyService) {
        this.authService = authService;
        this.catalogService = catalogService;
        this.watchPartyService = watchPartyService;

        setLayout(new BorderLayout(14, 14));
        setBackground(CinePulseTheme.BG_DARK);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        RoundedPanel leftCol = new RoundedPanel(16, CinePulseTheme.BG_SURFACE, new BorderLayout(10, 10));
        leftCol.setBorder(new EmptyBorder(14, 14, 14, 14));
        leftCol.setPreferredSize(new Dimension(280, 520));

        JLabel roomsLbl = new JLabel("Active Watch Rooms");
        roomsLbl.setForeground(CinePulseTheme.TEXT_PRIMARY);
        roomsLbl.setFont(CinePulseTheme.FONT_SUBTITLE);

        roomsList.setBackground(CinePulseTheme.BG_INPUT);
        roomsList.setForeground(CinePulseTheme.TEXT_PRIMARY);
        roomsList.setFont(CinePulseTheme.FONT_BODY);
        roomsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roomsList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectedParty = roomsList.getSelectedValue();
                refreshSelectedRoomDetails();
            }
        });

        JPanel createBox = new JPanel();
        createBox.setOpaque(false);
        createBox.setLayout(new BoxLayout(createBox, BoxLayout.Y_AXIS));
        JLabel hostLbl = new JLabel("Host New Watch Party");
        hostLbl.setForeground(CinePulseTheme.ACCENT_TEAL);
        hostLbl.setFont(CinePulseTheme.FONT_SUBTITLE);

        JTextField roomNameField = CinePulseTheme.createTextField(14);
        JComboBox<MoodTag> moodBox = CinePulseTheme.createComboBox(MoodTag.values());
        hostMediaBox.setBackground(CinePulseTheme.BG_INPUT);
        hostMediaBox.setForeground(CinePulseTheme.TEXT_PRIMARY);

        JButton hostBtn = CinePulseTheme.createPrimaryButton("+ Create Room");
        hostBtn.addActionListener(e -> {
            String name = roomNameField.getText().trim();
            MediaContent media = (MediaContent) hostMediaBox.getSelectedItem();
            MoodTag mood = (MoodTag) moodBox.getSelectedItem();
            if (name.isEmpty() || media == null) {
                JOptionPane.showMessageDialog(this, "Enter a room name and pick a starting title.");
                return;
            }
            try {
                WatchParty created = watchPartyService.createWatchParty(authService.getCurrentUser(), name, media, mood);
                roomNameField.setText("");
                refreshAllRooms();
                roomsList.setSelectedValue(created, true);
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Plan Restriction", JOptionPane.WARNING_MESSAGE);
            }
        });

        createBox.add(hostLbl);
        createBox.add(Box.createVerticalStrut(6));
        createBox.add(roomNameField);
        createBox.add(Box.createVerticalStrut(6));
        createBox.add(hostMediaBox);
        createBox.add(Box.createVerticalStrut(6));
        createBox.add(moodBox);
        createBox.add(Box.createVerticalStrut(8));
        createBox.add(hostBtn);

        leftCol.add(roomsLbl, BorderLayout.NORTH);
        leftCol.add(new JScrollPane(roomsList), BorderLayout.CENTER);
        leftCol.add(createBox, BorderLayout.SOUTH);

        RoundedPanel centerCol = new RoundedPanel(16, CinePulseTheme.BG_SURFACE, new BorderLayout(10, 10));
        centerCol.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel stageHeader = new JPanel(new BorderLayout(8, 4));
        stageHeader.setOpaque(false);
        activeRoomTitle.setForeground(CinePulseTheme.TEXT_PRIMARY);
        activeRoomTitle.setFont(CinePulseTheme.FONT_TITLE);
        nowPlayingLabel.setForeground(CinePulseTheme.ACCENT_GOLD);
        nowPlayingLabel.setFont(CinePulseTheme.FONT_BODY);

        JPanel roomActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        roomActions.setOpaque(false);
        JButton joinBtn = CinePulseTheme.createStyledButton("Join Room", CinePulseTheme.ACCENT_TEAL, Color.BLACK);
        joinBtn.addActionListener(e -> {
            if (selectedParty == null || authService.getCurrentUser() == null) {
                return;
            }
            boolean added = watchPartyService.joinParty(selectedParty, authService.getCurrentUser());
            if (!added) {
                JOptionPane.showMessageDialog(this, "You are already in this watch party (deduplicated via HashSet).");
            }
            refreshAllRooms();
        });

        JButton playNextBtn = CinePulseTheme.createPrimaryButton("Play Next (PriorityQueue) ▶");
        playNextBtn.addActionListener(e -> {
            if (selectedParty == null) {
                return;
            }
            QueuedTitle next = watchPartyService.advanceToNextTitle(selectedParty);
            if (next == null) {
                JOptionPane.showMessageDialog(this, "Up Next PriorityQueue is empty. Enqueue a title first!");
            }
            refreshSelectedRoomDetails();
        });

        roomActions.add(joinBtn);
        roomActions.add(playNextBtn);

        JPanel titleWrap = new JPanel();
        titleWrap.setOpaque(false);
        titleWrap.setLayout(new BoxLayout(titleWrap, BoxLayout.Y_AXIS));
        titleWrap.add(activeRoomTitle);
        titleWrap.add(nowPlayingLabel);

        stageHeader.add(titleWrap, BorderLayout.WEST);
        stageHeader.add(roomActions, BorderLayout.EAST);

        chatArea.setEditable(false);
        chatArea.setBackground(CinePulseTheme.BG_INPUT);
        chatArea.setForeground(CinePulseTheme.TEXT_PRIMARY);
        chatArea.setFont(CinePulseTheme.FONT_BODY);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel chatInputArea = new JPanel(new BorderLayout(8, 8));
        chatInputArea.setOpaque(false);

        JPanel emojiRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        emojiRow.setOpaque(false);
        String[] reactions = {"🔥 Fire!", "🤯 Mind Blown!", "😂 Hilarious!", "👏 Masterpiece!", "🍿 Popcorn Ready!"};
        for (String r : reactions) {
            JButton rx = CinePulseTheme.createSecondaryButton(r);
            rx.addActionListener(e -> sendChat(r));
            emojiRow.add(rx);
        }

        JTextField msgField = CinePulseTheme.createTextField(24);
        JButton sendBtn = CinePulseTheme.createPrimaryButton("Send");
        sendBtn.addActionListener(e -> {
            sendChat(msgField.getText());
            msgField.setText("");
        });
        msgField.addActionListener(e -> {
            sendChat(msgField.getText());
            msgField.setText("");
        });

        JPanel inputRow = new JPanel(new BorderLayout(8, 0));
        inputRow.setOpaque(false);
        inputRow.add(msgField, BorderLayout.CENTER);
        inputRow.add(sendBtn, BorderLayout.EAST);

        chatInputArea.add(emojiRow, BorderLayout.NORTH);
        chatInputArea.add(inputRow, BorderLayout.SOUTH);

        centerCol.add(stageHeader, BorderLayout.NORTH);
        centerCol.add(new JScrollPane(chatArea), BorderLayout.CENTER);
        centerCol.add(chatInputArea, BorderLayout.SOUTH);

        RoundedPanel rightCol = new RoundedPanel(16, CinePulseTheme.BG_SURFACE, new BorderLayout(10, 10));
        rightCol.setBorder(new EmptyBorder(14, 14, 14, 14));
        rightCol.setPreferredSize(new Dimension(290, 520));

        JPanel participantsBox = new JPanel(new BorderLayout(6, 6));
        participantsBox.setOpaque(false);
        JLabel partLbl = new JLabel("Participants (HashSet)");
        partLbl.setForeground(CinePulseTheme.ACCENT_TEAL);
        partLbl.setFont(CinePulseTheme.FONT_SUBTITLE);
        JList<String> partList = new JList<>(participantsModel);
        partList.setBackground(CinePulseTheme.BG_INPUT);
        partList.setForeground(CinePulseTheme.TEXT_PRIMARY);
        partList.setFont(CinePulseTheme.FONT_BODY);
        participantsBox.add(partLbl, BorderLayout.NORTH);
        participantsBox.add(new JScrollPane(partList), BorderLayout.CENTER);
        participantsBox.setPreferredSize(new Dimension(260, 170));

        JPanel queueBox = new JPanel(new BorderLayout(6, 6));
        queueBox.setOpaque(false);
        JLabel qLbl = new JLabel("Smart Up-Next (PriorityQueue)");
        qLbl.setForeground(CinePulseTheme.ACCENT_VIOLET);
        qLbl.setFont(CinePulseTheme.FONT_SUBTITLE);

        JList<String> qList = new JList<>(queueModel);
        qList.setBackground(CinePulseTheme.BG_INPUT);
        qList.setForeground(CinePulseTheme.TEXT_PRIMARY);
        qList.setFont(CinePulseTheme.FONT_SMALL);

        JPanel enqueueControls = new JPanel(new BorderLayout(6, 6));
        enqueueControls.setOpaque(false);
        enqueueMediaBox.setBackground(CinePulseTheme.BG_INPUT);
        enqueueMediaBox.setForeground(CinePulseTheme.TEXT_PRIMARY);
        JButton addQBtn = CinePulseTheme.createStyledButton("+ Enqueue Title", CinePulseTheme.ACCENT_VIOLET, Color.WHITE);
        addQBtn.addActionListener(e -> {
            if (selectedParty == null) {
                return;
            }
            MediaContent m = (MediaContent) enqueueMediaBox.getSelectedItem();
            if (m != null) {
                watchPartyService.enqueueUpNext(selectedParty, m);
                refreshSelectedRoomDetails();
            }
        });
        enqueueControls.add(enqueueMediaBox, BorderLayout.NORTH);
        enqueueControls.add(addQBtn, BorderLayout.SOUTH);

        queueBox.add(qLbl, BorderLayout.NORTH);
        queueBox.add(new JScrollPane(qList), BorderLayout.CENTER);
        queueBox.add(enqueueControls, BorderLayout.SOUTH);

        rightCol.add(participantsBox, BorderLayout.NORTH);
        rightCol.add(queueBox, BorderLayout.CENTER);

        add(leftCol, BorderLayout.WEST);
        add(centerCol, BorderLayout.CENTER);
        add(rightCol, BorderLayout.EAST);
    }

    public void refreshAllRooms() {
        WatchParty prev = selectedParty;
        roomsModel.clear();
        List<WatchParty> all = watchPartyService.getAllParties();
        for (WatchParty wp : all) {
            roomsModel.addElement(wp);
        }

        enqueueMediaBox.removeAllItems();
        hostMediaBox.removeAllItems();
        for (MediaContent m : catalogService.getAllMedia()) {
            enqueueMediaBox.addItem(m);
            hostMediaBox.addItem(m);
        }

        if (prev != null && all.contains(prev)) {
            roomsList.setSelectedValue(prev, true);
        } else if (!all.isEmpty()) {
            roomsList.setSelectedIndex(0);
            selectedParty = all.get(0);
        }
        refreshSelectedRoomDetails();
    }

    private void refreshSelectedRoomDetails() {
        participantsModel.clear();
        queueModel.clear();
        chatArea.setText("");

        if (selectedParty == null) {
            activeRoomTitle.setText("No Watch Room Selected");
            nowPlayingLabel.setText("");
            return;
        }

        activeRoomTitle.setText(selectedParty.getRoomName() + " • Mood: " + selectedParty.getRoomMood().getDisplayName());
        String mediaTitle = catalogService.findById(selectedParty.getCurrentMediaId())
                .map(m -> m.getTitle() + " [" + m.getFormatLabel() + "]")
                .orElse(selectedParty.getCurrentMediaId());
        nowPlayingLabel.setText("Now Co-Viewing: " + mediaTitle + "  |  Host: " + selectedParty.getHostDisplayName());

        for (String name : selectedParty.getParticipantNames()) {
            participantsModel.addElement("● " + name);
        }

        int rank = 1;
        for (QueuedTitle qt : selectedParty.getOrderedUpNextSnapshot()) {
            queueModel.addElement("#" + rank + " " + qt.toString());
            rank++;
        }

        StringBuilder log = new StringBuilder();
        for (ChatMessage msg : selectedParty.getChatLog()) {
            log.append(msg.getFormattedLine()).append("\n");
        }
        chatArea.setText(log.toString());
    }

    private void sendChat(String text) {
        BaseUser user = authService.getCurrentUser();
        if (selectedParty == null || user == null || text == null || text.trim().isEmpty()) {
            return;
        }
        watchPartyService.postMessage(selectedParty, user, text);
        refreshSelectedRoomDetails();
    }
}
