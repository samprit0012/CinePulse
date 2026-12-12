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
        List<Movie> starterMovies = List.of(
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
                        true),
                new Movie(
                        "The Cabinet of Dr. Caligari",
                        "Horror",
                        "A German Expressionist silent film in which a mysterious hypnotist and his somnambulist become linked to a series of crimes. The 1920 film is public domain. Source: https://archive.org/details/thecabinetofdrcaligari",
                        1920,
                        4298,
                        0.0,
                        "https://archive.org/download/thecabinetofdrcaligari/KabinettDesDoktorCaligariDas_512kb.mp4",
                        "https://archive.org/services/img/thecabinetofdrcaligari",
                        null,
                        false),
                new Movie(
                        "Sherlock Jr.",
                        "Comedy",
                        "Buster Keaton stars as a cinema projectionist who dreams himself into a film and becomes a detective. Public Domain Mark source: https://archive.org/details/sherlock-jr_202504",
                        1924,
                        2648,
                        0.0,
                        "https://archive.org/download/sherlock-jr_202504/sherlock-jr.mp4",
                        "https://archive.org/services/img/sherlock-jr_202504",
                        null,
                        false),
                new Movie(
                        "The General",
                        "Comedy",
                        "Buster Keaton's silent comedy follows a locomotive engineer trying to recover his stolen train. Public-domain source: https://archive.org/details/TheGeneral",
                        1926,
                        4039,
                        0.0,
                        "https://archive.org/download/TheGeneral/The_General_512kb.mp4",
                        "https://archive.org/services/img/TheGeneral",
                        null,
                        true),
                new Movie(
                        "Nosferatu",
                        "Horror",
                        "F. W. Murnau's silent vampire classic, released in 1922. Public Domain Mark source: https://archive.org/details/nosferatu_202504",
                        1922,
                        5658,
                        0.0,
                        "https://archive.org/download/nosferatu_202504/Nosferatu.mp4",
                        "https://archive.org/services/img/nosferatu_202504",
                        null,
                        true),
                new Movie(
                        "A Trip to the Moon",
                        "Sci-Fi",
                        "Georges Melies' pioneering silent fantasy sends astronomers on an imaginative voyage. This freely shared copy is CC BY 3.0. Source: https://archive.org/details/ATripToTheMoon20Fps",
                        1902,
                        678,
                        0.0,
                        "https://archive.org/download/ATripToTheMoon20Fps/TripToTheMoon20Fps.mp4",
                        "https://archive.org/services/img/ATripToTheMoon20Fps",
                        null,
                        false),
                new Movie(
                        "The Fall of the House of Usher",
                        "Horror",
                        "A striking silent adaptation of Edgar Allan Poe's tale of a decaying family and its mansion. Shared under CC BY 3.0. Source: https://archive.org/details/TheFallOfTheHouseOfUsher1928",
                        1928,
                        770,
                        0.0,
                        "https://archive.org/download/TheFallOfTheHouseOfUsher1928/The-Fall-of-the-House-of-Usher.mp4",
                        "https://archive.org/services/img/TheFallOfTheHouseOfUsher1928",
                        null,
                        false),
                new Movie(
                        "The Balloonatic",
                        "Comedy",
                        "Buster Keaton finds himself in an increasingly chaotic adventure involving an air balloon. Shared under CC BY 3.0. Source: https://archive.org/details/TheBalloonatic_697",
                        1923,
                        1318,
                        0.0,
                        "https://archive.org/download/TheBalloonatic_697/balloonatic.mp4",
                        "https://archive.org/services/img/TheBalloonatic_697",
                        null,
                        false),
                new Movie(
                        "The Nut",
                        "Comedy",
                        "Douglas Fairbanks stars as an eccentric inventor trying to win over investors and help children in his neighborhood. Shared under CC BY 3.0. Source: https://archive.org/details/The_Nut",
                        1921,
                        4468,
                        0.0,
                        "https://archive.org/download/The_Nut/The_Nut_512kb.mp4",
                        "https://archive.org/services/img/The_Nut",
                        null,
                        false),
                new Movie(
                        "His Picture in the Papers",
                        "Comedy",
                        "Douglas Fairbanks plays a young man chasing fame, headlines, and a locomotive-bound adventure. Shared under CC BY 3.0. Source: https://archive.org/details/His_Picture_in_the_Papers",
                        1916,
                        3717,
                        0.0,
                        "https://archive.org/download/His_Picture_in_the_Papers/His_Picture_in_the_Papers_512kb.mp4",
                        "https://archive.org/services/img/His_Picture_in_the_Papers",
                        null,
                        false),
                new Movie(
                        "Nagar Darpane",
                        "Bengali Drama",
                        "Bengali drama featuring Uttam Kumar, Supriya Devi, and Kaberi Bose. Free full-film upload from Bengali Movies - Angel Digital: https://www.youtube.com/watch?v=A2ex6qNcU0U",
                        1975,
                        6894,
                        0.0,
                        "https://www.youtube.com/watch?v=A2ex6qNcU0U",
                        "https://i.ytimg.com/vi/A2ex6qNcU0U/hqdefault.jpg",
                        null,
                        false),
                new Movie(
                        "Paka Dekha",
                        "Bengali Comedy",
                        "Bengali comedy-drama featuring Mahua Roy Choudhury, Rabi Ghosh, and Utpal Dutt. Free full-film upload from Bengali Movies - Angel Digital: https://www.youtube.com/watch?v=lhpbPD5xDU0",
                        1980,
                        5740,
                        0.0,
                        "https://www.youtube.com/watch?v=lhpbPD5xDU0",
                        "https://i.ytimg.com/vi/lhpbPD5xDU0/hqdefault.jpg",
                        null,
                        false),
                new Movie(
                        "Amanush",
                        "Bengali Drama",
                        "Bengali/Hindi romantic drama featuring Uttam Kumar, Sharmila Tagore, and Utpal Dutt. Free full-film upload from Echo Bengali Movie: https://www.youtube.com/watch?v=sz818hlgj-E",
                        1975,
                        8780,
                        0.0,
                        "https://www.youtube.com/watch?v=sz818hlgj-E",
                        "https://i.ytimg.com/vi/sz818hlgj-E/hqdefault.jpg",
                        null,
                        false));
        List<Movie> missingMovies = starterMovies.stream()
                .filter(movie -> !movies.existsByTitleIgnoreCase(movie.getTitle()))
                .toList();
        if (!missingMovies.isEmpty()) {
            movies.saveAll(missingMovies);
            LOGGER.info("Added {} missing open-movie samples to the catalog.", missingMovies.size());
        }
    }
}
