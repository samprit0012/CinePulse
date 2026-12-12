package com.cinepulse.service;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.plan.SubscriptionPlan;
import com.cinepulse.model.user.BaseUser;
import com.cinepulse.model.user.ViewerUser;
import com.cinepulse.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AuthService {
    private final UserRepository userRepository;
    private BaseUser currentUser;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<BaseUser> login(String email, String password) {
        Optional<BaseUser> found = userRepository.findByEmail(email);
        if (found.isPresent() && found.get().verifyPassword(password)) {
            this.currentUser = found.get();
            return found;
        }
        return Optional.empty();
    }

    public void quickSwitchUser(BaseUser user) {
        this.currentUser = user;
    }

    public ViewerUser registerViewer(String displayName, String email, String password, SubscriptionPlan plan, MoodTag favoriteMood) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        String userId = "USR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        ViewerUser user = new ViewerUser(userId, displayName.trim(), email.trim().toLowerCase(), password, plan, favoriteMood);
        userRepository.save(user);
        this.currentUser = user;
        return user;
    }

    public BaseUser getCurrentUser() {
        return currentUser;
    }

    public List<BaseUser> getAllUsers() {
        return userRepository.findAll();
    }

    public void logout() {
        this.currentUser = null;
    }
}
