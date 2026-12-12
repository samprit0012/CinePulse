package com.cinepulse.repository;

import com.cinepulse.model.party.WatchParty;
import java.util.List;
import java.util.Optional;

public interface WatchPartyRepository {
    void save(WatchParty party);
    Optional<WatchParty> findById(String partyId);
    List<WatchParty> findAll();
    boolean deleteById(String partyId);
}
