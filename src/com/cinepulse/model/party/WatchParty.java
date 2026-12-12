package com.cinepulse.model.party;

import com.cinepulse.model.MoodTag;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

public class WatchParty {
    private final String partyId;
    private final String roomName;
    private final String hostUserId;
    private final String hostDisplayName;
    private String currentMediaId;
    private final MoodTag roomMood;
    private final Set<String> participantNames;
    private final Set<String> participantUserIds;
    private final List<ChatMessage> chatLog;
    private final PriorityQueue<QueuedTitle> upNextQueue;
    private int syncedProgressPercent;

    public WatchParty(
            String partyId,
            String roomName,
            String hostUserId,
            String hostDisplayName,
            String currentMediaId,
            MoodTag roomMood) {
        this.partyId = partyId;
        this.roomName = roomName;
        this.hostUserId = hostUserId;
        this.hostDisplayName = hostDisplayName;
        this.currentMediaId = currentMediaId;
        this.roomMood = roomMood;
        this.participantNames = new HashSet<>();
        this.participantUserIds = new HashSet<>();
        this.chatLog = new ArrayList<>();
        this.upNextQueue = new PriorityQueue<>();
        this.syncedProgressPercent = 12;
        addParticipant(hostUserId, hostDisplayName);
    }

    public String getPartyId() {
        return partyId;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getHostUserId() {
        return hostUserId;
    }

    public String getHostDisplayName() {
        return hostDisplayName;
    }

    public String getCurrentMediaId() {
        return currentMediaId;
    }

    public void setCurrentMediaId(String currentMediaId) {
        this.currentMediaId = currentMediaId;
        this.syncedProgressPercent = 0;
    }

    public MoodTag getRoomMood() {
        return roomMood;
    }

    public boolean addParticipant(String userId, String displayName) {
        participantUserIds.add(userId);
        return participantNames.add(displayName);
    }

    public boolean removeParticipant(String userId, String displayName) {
        if (userId.equals(hostUserId)) {
            return false;
        }
        participantUserIds.remove(userId);
        return participantNames.remove(displayName);
    }

    public Set<String> getParticipantNames() {
        return Collections.unmodifiableSet(participantNames);
    }

    public Set<String> getParticipantUserIds() {
        return Collections.unmodifiableSet(participantUserIds);
    }

    public void addChatMessage(ChatMessage message) {
        if (message != null) {
            chatLog.add(message);
        }
    }

    public List<ChatMessage> getChatLog() {
        return Collections.unmodifiableList(chatLog);
    }

    public void enqueueTitle(QueuedTitle queuedTitle) {
        if (queuedTitle != null) {
            upNextQueue.offer(queuedTitle);
        }
    }

    public QueuedTitle pollNextTitle() {
        QueuedTitle next = upNextQueue.poll();
        if (next != null) {
            this.currentMediaId = next.getMedia().getMediaId();
            this.syncedProgressPercent = 0;
        }
        return next;
    }

    public List<QueuedTitle> getOrderedUpNextSnapshot() {
        List<QueuedTitle> snapshot = new ArrayList<>(upNextQueue);
        Collections.sort(snapshot);
        return snapshot;
    }

    public int getSyncedProgressPercent() {
        return syncedProgressPercent;
    }

    public void setSyncedProgressPercent(int syncedProgressPercent) {
        this.syncedProgressPercent = Math.max(0, Math.min(100, syncedProgressPercent));
    }

    @Override
    public String toString() {
        return roomName + " (" + participantNames.size() + " watching • " + roomMood.getDisplayName() + ")";
    }
}
