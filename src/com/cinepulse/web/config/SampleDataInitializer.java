package com.cinepulse.web.config;

import com.cinepulse.web.domain.Account;
import com.cinepulse.web.domain.AccountRole;
import com.cinepulse.web.domain.Movie;
import com.cinepulse.web.repository.AccountRepository;
import com.cinepulse.web.repository.MovieRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SampleDataInitializer implements ApplicationRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(SampleDataInitializer.class);

    private final AccountRepository accounts;
    private final MovieRepository movies;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public SampleDataInitializer(
            AccountRepository accounts,
            MovieRepository movies,
            PasswordEncoder passwordEncoder,
            @Value("${cinepulse.admin.email:}") String adminEmail,
            @Value("${cinepulse.admin.password:}") String adminPassword) {
        this.accounts = accounts;
        this.movies = movies;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedAdmin();
        seedMovies();
    }

    private void seedAdmin() {
        if (adminEmail.isBlank() || adminPassword.length() < 12) {
            LOGGER.warn("No admin account created. Set CINEPULSE_ADMIN_EMAIL and a CINEPULSE_ADMIN_PASSWORD of at least 12 characters.");
            return;
        }
        String normalizedEmail = adminEmail.trim().toLowerCase();
        if (accounts.findByEmailIgnoreCase(normalizedEmail).isEmpty()) {
            accounts.save(new Account(
                    "CinePulse Administrator",
                    normalizedEmail,
                    passwordEncoder.encode(adminPassword),
                    AccountRole.ADMIN));
            LOGGER.info("Seeded the configured CinePulse administrator account.");
        }
    }

    private void seedMovies() {
        if (movies.count() != 0) {
            return;
        }
        movies.saveAll(List.of(
                new Movie(
                        "Big Buck Bunny",
                        "Animation",
                        "A playful Blender Foundation short about a gentle giant and three mischievous bullies.",
                        2008,
                        33,
                        8.0,
                        "https://media.w3.org/2010/05/bunny/trailer.mp4",
                        false),
                new Movie(
                        "Sintel",
                        "Fantasy",
                        "A young woman begins a perilous journey to find a dragon she once rescued.",
                        2010,
                        52,
                        7.4,
                        "https://media.w3.org/2010/05/sintel/trailer.mp4",
                        true),
                new Movie(
                        "Elephants Dream",
                        "Sci-Fi",
                        "Two travelers explore a strange, shifting machine-world in the first Blender Foundation open movie.",
                        2006,
                        658,
                        7.2,
                        "https://download.blender.org/ED/elephantsdream-480-h264-st-aac.mov",
                        true)));
        LOGGER.info("Seeded the open-movie sample catalog.");
    }
}
