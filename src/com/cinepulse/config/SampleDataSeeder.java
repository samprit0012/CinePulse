package com.cinepulse.config;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.Review;
import com.cinepulse.model.StreamQuality;
import com.cinepulse.model.WatchHistoryEntry;
import com.cinepulse.model.media.Episode;
import com.cinepulse.model.media.InteractiveFilm;
import com.cinepulse.model.media.LivePremiereEvent;
import com.cinepulse.model.media.MediaContent;
import com.cinepulse.model.media.Movie;
import com.cinepulse.model.media.StoryChoice;
import com.cinepulse.model.media.StoryNode;
import com.cinepulse.model.media.WebSeries;
import com.cinepulse.model.party.ChatMessage;
import com.cinepulse.model.party.WatchParty;
import com.cinepulse.model.plan.CinephileUltraPlan;
import com.cinepulse.model.plan.FreeAdPlan;
import com.cinepulse.model.plan.StandardPlan;
import com.cinepulse.model.user.AdminUser;
import com.cinepulse.model.user.ViewerUser;
import com.cinepulse.repository.MediaRepository;
import com.cinepulse.repository.UserRepository;
import com.cinepulse.repository.WatchHistoryRepository;
import com.cinepulse.service.WatchPartyService;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SampleDataSeeder {
    public static void seed(RepositoryFactory factory, WatchPartyService watchPartyService) {
        MediaRepository mediaRepo = factory.getMediaRepository();
        UserRepository userRepo = factory.getUserRepository();
        WatchHistoryRepository historyRepo = factory.getWatchHistoryRepository();

        ViewerUser freeUser = new ViewerUser(
                "USR-101", "Aarav Sen", "aarav@cinepulse.io", "pass123",
                new FreeAdPlan(), MoodTag.CHILL);
        ViewerUser stdUser = new ViewerUser(
                "USR-102", "Riya Kapoor", "riya@cinepulse.io", "pass123",
                new StandardPlan(), MoodTag.MIND_BENDING);
        ViewerUser ultraUser = new ViewerUser(
                "USR-103", "Aniket Das", "aniket@cinepulse.io", "pass123",
                new CinephileUltraPlan(), MoodTag.ADRENALINE);
        AdminUser adminUser = new AdminUser(
                "ADM-001", "Meera Nair", "admin@cinepulse.io", "admin123",
                "Catalog & Platform Analytics");

        userRepo.save(freeUser);
        userRepo.save(stdUser);
        userRepo.save(ultraUser);
        userRepo.save(adminUser);

        Movie m1 = new Movie("MED-001", "Velocity Zero", "Sci-Fi Action",
                "A disgraced orbital pilot hijacks a gravity tug to stop a rogue debris storm before it hits Mumbai.",
                2025, 118, 4.7, 148200, StreamQuality.UHD_4K,
                Set.of(MoodTag.ADRENALINE, MoodTag.MIND_BENDING), "Vikramaditya Rao", 2450.0);
        Movie m2 = new Movie("MED-002", "Monsoon Postcards", "Indie Drama",
                "Two strangers swap forgotten letters discovered inside a heritage bookstore in North Kolkata.",
                2024, 96, 4.6, 89400, StreamQuality.HD_1080P,
                Set.of(MoodTag.CHILL, MoodTag.NOSTALGIC, MoodTag.FEEL_GOOD), "Srijita Bose", 1620.0);
        Movie m3 = new Movie("MED-003", "Glass Meridian", "Psychological Thriller",
                "A forensic audio engineer detects an impossible future timestamp hidden inside an old court recording.",
                2025, 108, 4.8, 173500, StreamQuality.UHD_4K,
                Set.of(MoodTag.MIND_BENDING, MoodTag.ADRENALINE), "Elena Vance", 2280.0);
        Movie m4 = new Movie("MED-004", "Chai & Vinyl", "Slice of Life",
                "Over one lazy Sunday in Darjeeling, a retired radio host helps his granddaughter cut her first album.",
                2023, 84, 4.5, 64100, StreamQuality.HD_1080P,
                Set.of(MoodTag.CHILL, MoodTag.FEEL_GOOD, MoodTag.NOSTALGIC), "Rohan Chatterjee", 1380.0);
        Movie m5 = new Movie("MED-005", "Neon Overdrive", "Cyberpunk Heist",
                "A neural courier has 45 minutes to outrun three syndicate drones across an elevated metro grid.",
                2026, 72, 4.4, 112900, StreamQuality.UHD_4K,
                Set.of(MoodTag.ADRENALINE), "Kenji Takahashi", 1590.0);

        WebSeries s1 = new WebSeries("MED-006", "Chronicle of the Ninth Gate", "Mystery Sci-Fi",
                "Every midnight, one metro station in the city vanishes from the map and returns with new passengers.",
                2025, 4.8, 215000, StreamQuality.UHD_4K,
                Set.of(MoodTag.MIND_BENDING, MoodTag.ADRENALINE), 2,
                List.of(
                        new Episode("EP-601", 1, 1, "Platform Zero", 44, "A commuter wakes up on a train with no driver."),
                        new Episode("EP-602", 1, 2, "Echoes in Copper", 48, "Station CCTV shows passengers from 1998."),
                        new Episode("EP-603", 1, 3, "The Ticket Collector", 42, "An investigator boards the midnight loop."),
                        new Episode("EP-604", 2, 1, "Signal Lost", 50, "The tunnel splits into two parallel timelines.")
                ));

        WebSeries s2 = new WebSeries("MED-007", "Bistro 1994", "Comedy Drama",
                "Four college friends try to keep a quirky rooftop cafe afloat during the summer of 1994.",
                2024, 4.6, 134000, StreamQuality.HD_1080P,
                Set.of(MoodTag.FEEL_GOOD, MoodTag.NOSTALGIC, MoodTag.CHILL), 1,
                List.of(
                        new Episode("EP-701", 1, 1, "Filter Coffee Crisis", 26, "The espresso machine breaks on opening night."),
                        new Episode("EP-702", 1, 2, "Cassette Mixtape", 28, "A local band auditions on the terrace."),
                        new Episode("EP-703", 1, 3, "Rain Check", 25, "A sudden storm traps a food critic inside.")
                ));

        WebSeries s3 = new WebSeries("MED-008", "Byte Sized Cosmos", "Docuseries",
                "Crisp 22-minute visual journeys into black holes, bioluminescent oceans, and quantum computing.",
                2025, 4.7, 98600, StreamQuality.UHD_4K,
                Set.of(MoodTag.CHILL, MoodTag.MIND_BENDING), 1,
                List.of(
                        new Episode("EP-801", 1, 1, "Light That Bends", 22, "Gravitational lensing explained visually."),
                        new Episode("EP-802", 1, 2, "Deep Sea Neon", 24, "Living lanterns 3,000 meters underwater."),
                        new Episode("EP-803", 1, 3, "Qubits at Zero", 21, "Inside dilution refrigerators near absolute zero.")
                ));

        WebSeries s4 = new WebSeries("MED-009", "Apex Circuit", "Sports Thriller",
                "Behind-the-visor telemetry and pit-wall drama across an electric street-racing championship.",
                2026, 4.5, 119200, StreamQuality.UHD_4K,
                Set.of(MoodTag.ADRENALINE, MoodTag.FEEL_GOOD), 1,
                List.of(
                        new Episode("EP-901", 1, 1, "Grid Penalty", 36, "A rookie starts last in torrential rain."),
                        new Episode("EP-902", 1, 2, "Battery Cliff", 38, "Final-lap energy gamble in Monaco."),
                        new Episode("EP-903", 1, 3, "Checkered Light", 40, "Championship decider under floodlights.")
                ));

        InteractiveFilm i1 = new InteractiveFilm("MED-010", "Fork in the Signal", "Interactive Sci-Fi",
                "You control Aria, a satellite operator who intercepts a distress call from her own voice ten minutes ahead.",
                2026, 42, 4.9, 188400, StreamQuality.UHD_4K,
                Set.of(MoodTag.MIND_BENDING, MoodTag.ADRENALINE),
                "N1", buildSignalStoryGraph(), 3);

        InteractiveFilm i2 = new InteractiveFilm("MED-011", "Midnight at Howrah Bridge", "Interactive Mystery",
                "Choose which clues to follow across vintage trams and river ferries before dawn erases the trail.",
                2025, 35, 4.7, 104300, StreamQuality.HD_1080P,
                Set.of(MoodTag.NOSTALGIC, MoodTag.MIND_BENDING),
                "H1", buildHowrahStoryGraph(), 2);

        InteractiveFilm i3 = new InteractiveFilm("MED-012", "Sunday Recipe Remix", "Interactive Feel-Good",
                "Guide a nervous home chef through a surprise family dinner where every spice choice changes the evening.",
                2024, 28, 4.4, 71200, StreamQuality.HD_1080P,
                Set.of(MoodTag.FEEL_GOOD, MoodTag.CHILL),
                "R1", buildRecipeStoryGraph(), 2);

        LivePremiereEvent l1 = new LivePremiereEvent("MED-013", "Solaris Symphony: Director's Live Cut", "Live Sci-Fi Premiere",
                "World premiere screening followed by live Q&A with the sound designer and composer.",
                2026, 95, 4.9, 52400, StreamQuality.UHD_4K,
                Set.of(MoodTag.MIND_BENDING, MoodTag.CHILL),
                LocalDateTime.now().plusHours(2), "Arundhati Sen", 120,
                Set.of("USR-102", "USR-103"));

        LivePremiereEvent l2 = new LivePremiereEvent("MED-014", "Retro 90s Indie Shorts Marathon", "Live Community Premiere",
                "Restored 16mm college short films streamed live with synchronized trivia and polls.",
                2026, 60, 4.6, 38900, StreamQuality.HD_1080P,
                Set.of(MoodTag.NOSTALGIC, MoodTag.FEEL_GOOD),
                LocalDateTime.now().plusHours(8), "Kabir Mukherjee", 80,
                Set.of("USR-101"));

        List<MediaContent> allMedia = List.of(m1, m2, m3, m4, m5, s1, s2, s3, s4, i1, i2, i3, l1, l2);
        for (MediaContent m : allMedia) {
            mediaRepo.save(m);
        }

        m1.addReview(new Review("REV-01", m1.getMediaId(), ultraUser.getUserId(), ultraUser.getDisplayName(), 5,
                "Insane zero-gravity sound design in 4K!"));
        i1.addReview(new Review("REV-02", i1.getMediaId(), stdUser.getUserId(), stdUser.getDisplayName(), 5,
                "Unlocked all 3 endings — the timeline twist caught me off guard."));
        s2.addReview(new Review("REV-03", s2.getMediaId(), freeUser.getUserId(), freeUser.getDisplayName(), 5,
                "Pure comfort watch for a 30-minute study break."));

        ultraUser.toggleWatchlist(m1.getMediaId());
        ultraUser.toggleWatchlist(i1.getMediaId());
        ultraUser.toggleWatchlist(l1.getMediaId());
        ultraUser.addDownload(m1.getMediaId());
        ultraUser.updatePlaybackProgress(m1.getMediaId(), 65);
        ultraUser.updatePlaybackProgress(s1.getMediaId(), 40);

        stdUser.toggleWatchlist(m3.getMediaId());
        stdUser.toggleWatchlist(i1.getMediaId());

        historyRepo.recordWatch(ultraUser.getUserId(),
                new WatchHistoryEntry("HIS-01", ultraUser.getUserId(), m1.getMediaId(), m1.getTitle(), 65));
        historyRepo.recordWatch(ultraUser.getUserId(),
                new WatchHistoryEntry("HIS-02", ultraUser.getUserId(), s1.getMediaId(), s1.getTitle(), 40));
        historyRepo.recordWatch(ultraUser.getUserId(),
                new WatchHistoryEntry("HIS-03", ultraUser.getUserId(), i1.getMediaId(), i1.getTitle(), 100));

        WatchParty p1 = watchPartyService.createWatchParty(
                ultraUser, "Friday Mind-Benders Club", i1, MoodTag.MIND_BENDING);
        watchPartyService.joinParty(p1, stdUser);
        watchPartyService.joinParty(p1, freeUser);
        p1.addChatMessage(new ChatMessage(stdUser.getUserId(), stdUser.getDisplayName(),
                "Vote to decode the anomaly first! 🔥"));
        p1.addChatMessage(new ChatMessage(freeUser.getUserId(), freeUser.getDisplayName(),
                "Agreed! Let's queue Solaris Symphony next."));
        watchPartyService.enqueueUpNext(p1, l1);
        watchPartyService.enqueueUpNext(p1, m3);
        watchPartyService.enqueueUpNext(p1, s1);

        WatchParty p2 = watchPartyService.createWatchParty(
                stdUser, "Late-Night Chill & Nostalgia", s2, MoodTag.NOSTALGIC);
        watchPartyService.joinParty(p2, freeUser);
        p2.addChatMessage(new ChatMessage(freeUser.getUserId(), freeUser.getDisplayName(),
                "Grabbed chai, ready for S1E1! ☕"));
        watchPartyService.enqueueUpNext(p2, m2);
        watchPartyService.enqueueUpNext(p2, l2);
    }

    private static Map<String, StoryNode> buildSignalStoryGraph() {
        Map<String, StoryNode> graph = new HashMap<>();
        graph.put("N1", new StoryNode("N1", "Scene 1: The 10-Minute Echo",
                "Console 4 flashes crimson. A voice identical to yours whispers: 'Do NOT reboot Relay-7.' Your commander demands an immediate reboot.",
                false, List.of(
                        new StoryChoice("Defy orders & trace the signal origin", "N2A", "Unlocks Anomaly Path"),
                        new StoryChoice("Obey commander & reboot Relay-7", "N2B", "Triggers Blackout Protocol")
                )));
        graph.put("N2A", new StoryNode("N2A", "Scene 2A: Ghost Telemetry",
                "The trace points inside your own sealed server vault. Inside sits a quantum transceiver humming at 432 Hz.",
                false, List.of(
                        new StoryChoice("Transmit warning back 10 minutes", "E1", "Closed Loop Ending"),
                        new StoryChoice("Pull the fiber link to break causality", "E2", "Shattered Timeline Ending")
                )));
        graph.put("N2B", new StoryNode("N2B", "Scene 2B: Orbital Silence",
                "Relay-7 restarts, erasing the anomaly log — but every clock in the control room jumps forward by 48 hours.",
                false, List.of(
                        new StoryChoice("Restore backup from cold tape", "E2", "Shattered Timeline Ending"),
                        new StoryChoice("Accept the new timeline & step outside", "E3", "New Horizon Ending")
                )));
        graph.put("E1", new StoryNode("E1", "Ending 1/3: The Bootstrap Loop",
                "Your own voice echoes across the console ten minutes earlier. You realize you were always the sender. [ENDING UNLOCKED]",
                true, List.of()));
        graph.put("E2", new StoryNode("E2", "Ending 2/3: Zero-Point Fracture",
                "The transceiver powers down and the starfield stabilizes. Causality holds, leaving only a single encrypted coordinates file. [ENDING UNLOCKED]",
                true, List.of()));
        graph.put("E3", new StoryNode("E3", "Ending 3/3: Dawn Over Sector 9",
                "You step onto the observation deck to see a quiet, unharmed skyline — the storm never happened. [ENDING UNLOCKED]",
                true, List.of()));
        return graph;
    }

    private static Map<String, StoryNode> buildHowrahStoryGraph() {
        Map<String, StoryNode> graph = new HashMap<>();
        graph.put("H1", new StoryNode("H1", "Scene 1: Fog on the Hooghly",
                "A brass pocket watch engraved with 'Tram 25' is slipped into your coat pocket near the flower market.",
                false, List.of(
                        new StoryChoice("Board the last midnight tram", "H2A", "Follows the Clockmaker"),
                        new StoryChoice("Take the ferry toward Prinsep Ghat", "H2B", "Follows the Courier")
                )));
        graph.put("H2A", new StoryNode("H2A", "Ending 1/2: The Clockmaker's Archive",
                "On Tram 25, an archivist reveals the watch opens a 1962 film reel hidden in an old cinema projection room. [ENDING UNLOCKED]",
                true, List.of()));
        graph.put("H2B", new StoryNode("H2B", "Ending 2/2: Lanterns on the River",
                "At the ghat, the courier trades the watch for a forgotten jazz vinyl and vanishes into the morning mist. [ENDING UNLOCKED]",
                true, List.of()));
        return graph;
    }

    private static Map<String, StoryNode> buildRecipeStoryGraph() {
        Map<String, StoryNode> graph = new HashMap<>();
        graph.put("R1", new StoryNode("R1", "Scene 1: Twenty Minutes to Dinner",
                "The guests arrive early and the biryani pot needs a bold finishing touch.",
                false, List.of(
                        new StoryChoice("Infuse saffron milk & caramelized onions", "R2A", "Classic Royal Finish"),
                        new StoryChoice("Try smoky charred-garlic butter", "R2B", "Fusion Surprise")
                )));
        graph.put("R2A", new StoryNode("R2A", "Ending 1/2: Grandmother's Approval",
                "The aroma fills the hallway — everyone asks for seconds and writes the recipe on the kitchen wall. [ENDING UNLOCKED]",
                true, List.of()));
        graph.put("R2B", new StoryNode("R2B", "Ending 2/2: Viral Family Fusion",
                "Your cousin films the sizzling unveil and the whole table invents a new Sunday tradition. [ENDING UNLOCKED]",
                true, List.of()));
        return graph;
    }
}
