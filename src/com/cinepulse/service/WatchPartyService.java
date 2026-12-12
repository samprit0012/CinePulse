package com.cinepulse.service;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.media.LivePremiereEvent;
import com.cinepulse.model.media.MediaContent;
import com.cinepulse.model.party.ChatMessage;
import com.cinepulse.model.party.QueuedTitle;
import com.cinepulse.model.party.WatchParty;
import com.cinepulse.model.user.BaseUser;
import com.cinepulse.model.user.ViewerUser;
import com.cinepulse.repository.WatchPartyRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class WatchPartyService {
    private final WatchPartyRepository watchPartyRepository;

    public WatchPartyService(WatchPartyRepository watchPartyRepository) {
        this.watchPartyRepository = watchPartyRepository;
    }

    public List<WatchParty> getAllParties() {
        return watchPartyRepository.findAll();
    }

    public Optional<WatchParty> findById(String partyId) {
        return watchPartyRepository.findById(partyId);
    }

    public WatchParty createWatchParty(BaseUser host, String roomName, MediaContent initialMedia, MoodTag roomMood) {
        if (host instanceof ViewerUser) {
            ViewerUser viewer = (ViewerUser) host;
            if (!viewer.getSubscriptionPlan().canHostWatchParty()) {
                throw new IllegalStateException(
                        "Watch-Party hosting requires Standard HD or Cinephile Ultra plan. Free plan members can join existing rooms.");
            }
        }
        String partyId = "PTY-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        WatchParty party = new WatchParty(
                partyId, roomName.trim(), host.getUserId(), host.getDisplayName(), initialMedia.getMediaId(), roomMood);
        party.addChatMessage(new ChatMessage("SYSTEM", "CinePulse Sync",
                host.getDisplayName() + " opened the room with \"" + initialMedia.getTitle() + "\"."));
        watchPartyRepository.save(party);
        return party;
    }

    public boolean joinParty(WatchParty party, BaseUser user) {
        boolean newlyAdded = party.addParticipant(user.getUserId(), user.getDisplayName());
        if (newlyAdded) {
            party.addChatMessage(new ChatMessage("SYSTEM", "CinePulse Sync", user.getDisplayName() + " joined the co-viewing room."));
            watchPartyRepository.save(party);
        }
        return newlyAdded;
    }

    public void postMessage(WatchParty party, BaseUser sender, String text) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        party.addChatMessage(new ChatMessage(sender.getUserId(), sender.getDisplayName(), text.trim()));
        watchPartyRepository.save(party);
    }

    public QueuedTitle enqueueUpNext(WatchParty party, MediaContent media) {
        double moodBoost = media.getMoodTags().contains(party.getRoomMood()) ? 45.0 : 15.0;
        double urgencyBoost = (media instanceof LivePremiereEvent)
                ? ((LivePremiereEvent) media).getPremiereUrgencyBonus()
                : 0.0;
        double score = Math.round((moodBoost + urgencyBoost + (media.getAverageRating() * 8.0)) * 10.0) / 10.0;
        String reason = urgencyBoost > 0
                ? "Premiere Urgency + Mood"
                : (media.getMoodTags().contains(party.getRoomMood()) ? "Exact Mood Match" : "Top Rated");
        QueuedTitle queued = new QueuedTitle(media, score, reason);
        party.enqueueTitle(queued);
        watchPartyRepository.save(party);
        return queued;
    }

    public QueuedTitle advanceToNextTitle(WatchParty party) {
        QueuedTitle next = party.pollNextTitle();
        if (next != null) {
            party.addChatMessage(new ChatMessage("SYSTEM", "CinePulse Sync",
                    "Now playing next from PriorityQueue: \"" + next.getMedia().getTitle() + "\" (" + next.getReason() + ")."));
            watchPartyRepository.save(party);
        }
        return next;
    }
}
