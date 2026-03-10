CREATE TABLE IF NOT EXISTS learning_events (
    event_id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    event_type TEXT NOT NULL,
    topic_id TEXT NOT NULL,
    score DOUBLE PRECISION,
    duration_seconds INTEGER,
    event_ts TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS user_topic_stats (
    user_id TEXT NOT NULL,
    topic_id TEXT NOT NULL,
    attempts INTEGER DEFAULT 0,
    avg_score DOUBLE PRECISION DEFAULT 0,
    wrong_count INTEGER DEFAULT 0,
    view_count INTEGER DEFAULT 0,
    case_count INTEGER DEFAULT 0,
    weak_signal BOOLEAN DEFAULT FALSE,
    last_event_ts TIMESTAMP,
    PRIMARY KEY (user_id, topic_id)
);

CREATE TABLE IF NOT EXISTS recommendation_signals (
    id SERIAL PRIMARY KEY,
    user_id TEXT NOT NULL,
    topic_id TEXT NOT NULL,
    recommended_topic_id TEXT NOT NULL,
    reason TEXT,
    priority TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);