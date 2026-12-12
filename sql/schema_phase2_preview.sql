CREATE TABLE subscription_plans (
    plan_id VARCHAR(20) PRIMARY KEY,
    plan_name VARCHAR(60) NOT NULL,
    monthly_price_inr DECIMAL(10, 2) NOT NULL,
    max_stream_quality VARCHAR(20) NOT NULL,
    max_offline_downloads INT NOT NULL,
    can_host_watch_party BOOLEAN NOT NULL,
    has_ads BOOLEAN NOT NULL
);

CREATE TABLE users (
    user_id VARCHAR(20) PRIMARY KEY,
    display_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    user_role VARCHAR(20) NOT NULL,
    plan_id VARCHAR(20),
    favorite_mood VARCHAR(30),
    department VARCHAR(80),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_plan FOREIGN KEY (plan_id) REFERENCES subscription_plans(plan_id)
);

CREATE TABLE media_content (
    media_id VARCHAR(20) PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    format_type VARCHAR(20) NOT NULL,
    genre VARCHAR(60) NOT NULL,
    synopsis TEXT NOT NULL,
    release_year INT NOT NULL,
    duration_minutes INT NOT NULL,
    base_rating DECIMAL(3, 2) NOT NULL,
    total_views INT DEFAULT 0,
    max_quality VARCHAR(20) NOT NULL,
    stream_url VARCHAR(255) NOT NULL,
    director_or_host VARCHAR(100),
    download_size_mb DECIMAL(10, 2),
    season_count INT,
    total_endings INT,
    scheduled_time TIMESTAMP,
    seat_capacity INT
);

CREATE TABLE media_mood_tags (
    media_id VARCHAR(20) NOT NULL,
    mood_tag VARCHAR(30) NOT NULL,
    PRIMARY KEY (media_id, mood_tag),
    CONSTRAINT fk_mood_media FOREIGN KEY (media_id) REFERENCES media_content(media_id) ON DELETE CASCADE
);

CREATE TABLE episodes (
    episode_id VARCHAR(20) PRIMARY KEY,
    media_id VARCHAR(20) NOT NULL,
    season_number INT NOT NULL,
    episode_number INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    duration_minutes INT NOT NULL,
    summary TEXT,
    CONSTRAINT fk_episode_media FOREIGN KEY (media_id) REFERENCES media_content(media_id) ON DELETE CASCADE
);

CREATE TABLE interactive_story_nodes (
    node_id VARCHAR(20) NOT NULL,
    media_id VARCHAR(20) NOT NULL,
    scene_title VARCHAR(150) NOT NULL,
    narrative_text TEXT NOT NULL,
    is_ending BOOLEAN NOT NULL,
    PRIMARY KEY (media_id, node_id),
    CONSTRAINT fk_node_media FOREIGN KEY (media_id) REFERENCES media_content(media_id) ON DELETE CASCADE
);

CREATE TABLE interactive_story_choices (
    choice_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    media_id VARCHAR(20) NOT NULL,
    from_node_id VARCHAR(20) NOT NULL,
    to_node_id VARCHAR(20) NOT NULL,
    choice_label VARCHAR(150) NOT NULL,
    impact_note VARCHAR(150),
    CONSTRAINT fk_choice_node FOREIGN KEY (media_id, from_node_id)
        REFERENCES interactive_story_nodes(media_id, node_id) ON DELETE CASCADE
);

CREATE TABLE reviews (
    review_id VARCHAR(20) PRIMARY KEY,
    media_id VARCHAR(20) NOT NULL,
    user_id VARCHAR(20) NOT NULL,
    stars INT NOT NULL CHECK (stars BETWEEN 1 AND 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_review_media FOREIGN KEY (media_id) REFERENCES media_content(media_id) ON DELETE CASCADE,
    CONSTRAINT fk_review_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE watch_history (
    history_id VARCHAR(20) PRIMARY KEY,
    user_id VARCHAR(20) NOT NULL,
    media_id VARCHAR(20) NOT NULL,
    progress_percent INT NOT NULL CHECK (progress_percent BETWEEN 0 AND 100),
    watched_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_history_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_history_media FOREIGN KEY (media_id) REFERENCES media_content(media_id) ON DELETE CASCADE
);

CREATE TABLE user_watchlist (
    user_id VARCHAR(20) NOT NULL,
    media_id VARCHAR(20) NOT NULL,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, media_id),
    CONSTRAINT fk_wl_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_wl_media FOREIGN KEY (media_id) REFERENCES media_content(media_id) ON DELETE CASCADE
);

CREATE TABLE user_downloads (
    user_id VARCHAR(20) NOT NULL,
    media_id VARCHAR(20) NOT NULL,
    downloaded_quality VARCHAR(20) NOT NULL,
    downloaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, media_id),
    CONSTRAINT fk_dl_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_dl_media FOREIGN KEY (media_id) REFERENCES media_content(media_id) ON DELETE CASCADE
);

CREATE TABLE watch_parties (
    party_id VARCHAR(20) PRIMARY KEY,
    room_name VARCHAR(120) NOT NULL,
    host_user_id VARCHAR(20) NOT NULL,
    current_media_id VARCHAR(20) NOT NULL,
    room_mood VARCHAR(30) NOT NULL,
    synced_progress_percent INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_party_host FOREIGN KEY (host_user_id) REFERENCES users(user_id),
    CONSTRAINT fk_party_media FOREIGN KEY (current_media_id) REFERENCES media_content(media_id)
);

CREATE TABLE watch_party_participants (
    party_id VARCHAR(20) NOT NULL,
    user_id VARCHAR(20) NOT NULL,
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (party_id, user_id),
    CONSTRAINT fk_pp_party FOREIGN KEY (party_id) REFERENCES watch_parties(party_id) ON DELETE CASCADE,
    CONSTRAINT fk_pp_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE watch_party_queue (
    queue_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    party_id VARCHAR(20) NOT NULL,
    media_id VARCHAR(20) NOT NULL,
    priority_score DECIMAL(6, 2) NOT NULL,
    reason VARCHAR(100),
    CONSTRAINT fk_pq_party FOREIGN KEY (party_id) REFERENCES watch_parties(party_id) ON DELETE CASCADE,
    CONSTRAINT fk_pq_media FOREIGN KEY (media_id) REFERENCES media_content(media_id) ON DELETE CASCADE
);
