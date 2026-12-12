package com.cinepulse.web.domain;

import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "cinepulse_movies")
public class Movie {
    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 80)
    private String genre;

    @Column(nullable = false, length = 4000)
    private String synopsis;

    @Column(nullable = false)
    private int releaseYear;

    @Column(nullable = false)
    private int durationSeconds;

    @Column(nullable = false)
    private double rating;

    @Column(nullable = false, length = 2048)
    private String streamUrl;

    @Column(length = 2048)
    private String posterUrl;

    @Column(length = 2048)
    private String backdropUrl;

    @Column(nullable = false)
    private boolean premium;

    @Column(nullable = false)
    private boolean active = true;

    protected Movie() {
    }

    public Movie(String title, String genre, String synopsis, int releaseYear,
            int durationSeconds, double rating, String streamUrl, boolean premium) {
        this(title, genre, synopsis, releaseYear, durationSeconds, rating, streamUrl, null, null, premium);
    }

    public Movie(String title, String genre, String synopsis, int releaseYear,
            int durationSeconds, double rating, String streamUrl, String posterUrl,
            String backdropUrl, boolean premium) {
        this.title = title;
        this.genre = genre;
        this.synopsis = synopsis;
        this.releaseYear = releaseYear;
        this.durationSeconds = durationSeconds;
        this.rating = rating;
        this.streamUrl = streamUrl;
        this.posterUrl = posterUrl;
        this.backdropUrl = backdropUrl;
        this.premium = premium;
        this.active = true;
    }

    @PrePersist
    void assignId() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public String getSynopsis() { return synopsis; }
    public int getReleaseYear() { return releaseYear; }
    public int getDurationSeconds() { return durationSeconds; }
    public double getRating() { return rating; }
    public String getStreamUrl() { return streamUrl; }
    public String getPosterUrl() { return posterUrl; }
    public String getBackdropUrl() { return backdropUrl; }
    public boolean isPremium() { return premium; }
    public boolean isActive() { return active; }

    public void update(String title, String genre, String synopsis, int releaseYear,
            int durationSeconds, double rating, String streamUrl, String posterUrl,
            String backdropUrl, boolean premium, boolean active) {
        this.title = title;
        this.genre = genre;
        this.synopsis = synopsis;
        this.releaseYear = releaseYear;
        this.durationSeconds = durationSeconds;
        this.rating = rating;
        this.streamUrl = streamUrl;
        this.posterUrl = posterUrl;
        this.backdropUrl = backdropUrl;
        this.premium = premium;
        this.active = active;
    }
}
