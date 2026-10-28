-- Struktur tabel MufradatAR. File ini adalah acuan tertulis skema database; saat aplikasi
-- dijalankan, tabel yang sama dibuat otomatis dari model ORM di app/models/.

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 1. Akun Pengguna
CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    username VARCHAR(50) UNIQUE NOT NULL,
    hashed_password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE NOT NULL,
    is_admin BOOLEAN DEFAULT FALSE NOT NULL,
    password_changed_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- 2. Sesi Perangkat / Login
CREATE TABLE IF NOT EXISTS sessions (
    session_id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    device_info VARCHAR(255),
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    expired_at TIMESTAMP WITHOUT TIME ZONE
);

-- 3. Token Reset Password (hanya hash yang disimpan, sekali pakai)
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash VARCHAR(64) UNIQUE NOT NULL,
    expires_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    used_at TIMESTAMP WITHOUT TIME ZONE,
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- 4. Cache Kosakata Arab (Kamus Publik)
CREATE TABLE IF NOT EXISTS vocab_cache (
    word_id SERIAL PRIMARY KEY,
    word VARCHAR(100) UNIQUE NOT NULL,
    harakat_text VARCHAR(150) NOT NULL,
    meaning VARCHAR(255) NOT NULL,
    phonetic VARCHAR(150),
    part_of_speech VARCHAR(50),
    first_cached_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_used_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    hit_count INTEGER DEFAULT 1 NOT NULL
);

-- Bank soal yang dikelola admin, terpisah dari cache OCR.
CREATE TABLE IF NOT EXISTS questions (
    word_id SERIAL PRIMARY KEY,
    harakat_text VARCHAR(150) NOT NULL,
    meaning VARCHAR(255) NOT NULL,
    phonetic VARCHAR(150),
    quiz_type VARCHAR(30) NOT NULL DEFAULT 'multiple_choice',
    image BYTEA
);

-- 5. Riwayat Scan Pengguna
CREATE TABLE IF NOT EXISTS scan_history (
    id SERIAL PRIMARY KEY,
    session_id UUID NOT NULL REFERENCES sessions(session_id) ON DELETE CASCADE,
    word_id INTEGER REFERENCES vocab_cache(word_id) ON DELETE SET NULL,
    confidence REAL DEFAULT 0.0 NOT NULL,
    latency_ms INTEGER DEFAULT 0 NOT NULL,
    scanned_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- 6. Percobaan & Jawaban Kuis
CREATE TABLE IF NOT EXISTS quiz_attempt (
    id SERIAL PRIMARY KEY,
    session_id UUID NOT NULL REFERENCES sessions(session_id) ON DELETE CASCADE,
    scan_id INTEGER REFERENCES scan_history(id) ON DELETE SET NULL,
    question_type VARCHAR(50) NOT NULL,
    selected_answer VARCHAR(255) NOT NULL,
    correct_answer VARCHAR(255) NOT NULL,
    is_correct BOOLEAN NOT NULL,
    answered_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- 7. Statistik Agregat Harian
CREATE TABLE IF NOT EXISTS usage_stats (
    id SERIAL PRIMARY KEY,
    log_date DATE UNIQUE NOT NULL,
    total_scans INTEGER DEFAULT 0 NOT NULL,
    unique_words INTEGER DEFAULT 0 NOT NULL,
    avg_latency_ms REAL DEFAULT 0.0 NOT NULL
);

-- Index Pencarian
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_sessions_user_id ON sessions(user_id);
CREATE INDEX IF NOT EXISTS idx_reset_tokens_user_id ON password_reset_tokens(user_id);
CREATE INDEX IF NOT EXISTS idx_reset_tokens_hash ON password_reset_tokens(token_hash);
CREATE INDEX IF NOT EXISTS idx_vocab_word ON vocab_cache(word);
CREATE INDEX IF NOT EXISTS idx_scan_session ON scan_history(session_id);
CREATE INDEX IF NOT EXISTS idx_quiz_session ON quiz_attempt(session_id);
CREATE INDEX IF NOT EXISTS idx_usage_log_date ON usage_stats(log_date);
