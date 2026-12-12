package com.cinepulse.repository.memory;

import com.cinepulse.model.party.WatchParty;
import com.cinepulse.repository.WatchPartyRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryWatchPartyRepository implements WatchPartyRepository {
    private final Map<String, WatchParty> storage = new HashMap<>();

    @Override
    public void save(WatchParty party) {
        storage.put(party.getPartyId(), party);
    }

    @Override
    public Optional<WatchParty> findById(String partyId) {
        return Optional.ofNullable(storage.get(partyId));
    }

    @Override
    public List<WatchParty> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public boolean deleteById(String partyId) {
        return storage.remove(partyId) != null;
    }
}
