package com.cinepulse.repository;

import com.cinepulse.model.user.BaseUser;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    void save(BaseUser user);
    Optional<BaseUser> findById(String userId);
    Optional<BaseUser> findByEmail(String email);
    List<BaseUser> findAll();
}
