-- Beyond Judgement : local SQLite save file (created automatically on first start)
-- Every table has its own integer primary key (<table>_id). The old text names (case1, clue names)
-- are kept in the "code" columns, so the story files keep working unchanged.

CREATE TABLE IF NOT EXISTS profile (
    profile_id    INTEGER PRIMARY KEY,
    name          TEXT NOT NULL DEFAULT '',
    settings_json TEXT,
    avatar        TEXT NOT NULL DEFAULT '',
    age_confirmed INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS cases (
    case_id     INTEGER PRIMARY KEY,
    code        TEXT NOT NULL UNIQUE,
    title       TEXT NOT NULL,
    description TEXT
);

CREATE TABLE IF NOT EXISTS clues (
    clue_id     INTEGER PRIMARY KEY,
    case_id     INTEGER NOT NULL,
    clue_type   TEXT NOT NULL,
    code        TEXT NOT NULL,
    name        TEXT NOT NULL,
    description TEXT,
    UNIQUE (case_id, clue_type, code),
    FOREIGN KEY (case_id) REFERENCES cases(case_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS player_progress (
    progress_id INTEGER PRIMARY KEY,
    profile_id  INTEGER NOT NULL,
    case_id     INTEGER NOT NULL,
    completed   INTEGER NOT NULL DEFAULT 0,
    save_json   TEXT,
    UNIQUE (profile_id, case_id),
    FOREIGN KEY (profile_id) REFERENCES profile(profile_id) ON DELETE CASCADE,
    FOREIGN KEY (case_id) REFERENCES cases(case_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS player_clues (
    player_clue_id INTEGER PRIMARY KEY,
    profile_id     INTEGER NOT NULL,
    clue_id        INTEGER NOT NULL,
    collected_at   TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (profile_id, clue_id),
    FOREIGN KEY (profile_id) REFERENCES profile(profile_id) ON DELETE CASCADE,
    FOREIGN KEY (clue_id) REFERENCES clues(clue_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS player_notes (
    note_id    INTEGER PRIMARY KEY,
    profile_id INTEGER NOT NULL,
    case_id    INTEGER NOT NULL,
    content    TEXT,
    UNIQUE (profile_id, case_id),
    FOREIGN KEY (profile_id) REFERENCES profile(profile_id) ON DELETE CASCADE,
    FOREIGN KEY (case_id) REFERENCES cases(case_id) ON DELETE CASCADE
);

-- Achievement & Detective Career dashboard (schema v5). One best record per case; replays only improve it.
CREATE TABLE IF NOT EXISTS career_case_records (
    record_id                 INTEGER PRIMARY KEY,
    profile_id                INTEGER NOT NULL,
    case_id                   INTEGER NOT NULL,
    best_score                INTEGER,
    grade                     TEXT,
    hint_score                REAL,
    deduction_score           REAL,
    hints_used                INTEGER NOT NULL DEFAULT 0,
    total_hints               INTEGER NOT NULL DEFAULT 0,
    correct_first_attempts    INTEGER NOT NULL DEFAULT 0,
    total_required_placements INTEGER NOT NULL DEFAULT 0,
    deduction_accuracy        REAL NOT NULL DEFAULT 0,
    completions               INTEGER NOT NULL DEFAULT 1,
    completed_at              TEXT,
    updated_at                TEXT,
    legacy_unscored           INTEGER NOT NULL DEFAULT 0,
    solved_questions          INTEGER NOT NULL DEFAULT 0,
    total_questions           INTEGER NOT NULL DEFAULT 0,
    wrong_rounds              INTEGER NOT NULL DEFAULT 0,
    scoring_version           INTEGER NOT NULL DEFAULT 1,
    UNIQUE (profile_id, case_id),
    FOREIGN KEY (profile_id) REFERENCES profile(profile_id) ON DELETE CASCADE,
    FOREIGN KEY (case_id) REFERENCES cases(case_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS career_stats (
    profile_id         INTEGER PRIMARY KEY,
    flawless_boards    INTEGER NOT NULL DEFAULT 0,
    boards_completed   INTEGER NOT NULL DEFAULT 0,
    no_hint_clears     INTEGER NOT NULL DEFAULT 0,
    current_s_streak   INTEGER NOT NULL DEFAULT 0,
    best_s_streak      INTEGER NOT NULL DEFAULT 0,
    total_completions  INTEGER NOT NULL DEFAULT 0,
    updated_at         TEXT,
    FOREIGN KEY (profile_id) REFERENCES profile(profile_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS career_achievements (
    unlock_id          INTEGER PRIMARY KEY,
    profile_id         INTEGER NOT NULL,
    achievement_code   TEXT NOT NULL,
    unlocked_at        TEXT NOT NULL,
    UNIQUE (profile_id, achievement_code),
    FOREIGN KEY (profile_id) REFERENCES profile(profile_id) ON DELETE CASCADE
);

-- Endings the player reached, one row per finished playthrough (added without a schema version change).
CREATE TABLE IF NOT EXISTS case_ending_history (
    ending_record_id INTEGER PRIMARY KEY,
    profile_id       INTEGER NOT NULL,
    case_id          INTEGER NOT NULL,
    run_key          TEXT NOT NULL,
    ending_id        TEXT NOT NULL,
    ending_title     TEXT NOT NULL,
    ending_type      TEXT NOT NULL,
    completed        INTEGER NOT NULL DEFAULT 1,
    completed_at     TEXT NOT NULL,
    UNIQUE (profile_id, case_id, run_key),
    FOREIGN KEY (profile_id) REFERENCES profile(profile_id) ON DELETE CASCADE,
    FOREIGN KEY (case_id) REFERENCES cases(case_id) ON DELETE CASCADE
);

INSERT OR IGNORE INTO profile(profile_id, name) VALUES (1, '');
