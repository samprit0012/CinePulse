package com.cinepulse.repository.memory;

import com.cinepulse.model.user.BaseUser;
import com.cinepulse.repository.UserRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryUserRepository implements UserRepository {
    private final Map<String, BaseUser> byId = new HashMap<>();
    private final Map<String, BaseUser> byEmail = new HashMap<>();

    @Override
    public void save(BaseUser user) {
        byId.put(user.getUserId(), user);
        byEmail.put(user.getEmail().toLowerCase(), user);
    }

    @Override
    public Optional<BaseUser> findById(String userId) {
        return Optional.ofNullable(byId.get(userId));
    }

    @Override
    public Optional<BaseUser> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(byEmail.get(email.trim().toLowerCase()));
    }

    @Override
    public List<BaseUser> findAll() {
        return new ArrayList<>(byId.values());
    }
}
