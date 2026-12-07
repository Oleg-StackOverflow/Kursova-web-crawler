-- Структура бази даних системи Web Crawler (SQLite)

CREATE TABLE IF NOT EXISTS sites (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    domain        TEXT    NOT NULL UNIQUE,
    base_url      TEXT    NOT NULL,
    first_visit   TEXT    NOT NULL,
    last_visit    TEXT    NOT NULL,
    visits_count  INTEGER NOT NULL DEFAULT 0,
    pages_count   INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS crawl_tasks (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    start_url    TEXT    NOT NULL,
    search_term  TEXT    NOT NULL,
    max_depth    INTEGER NOT NULL DEFAULT 2,
    max_pages    INTEGER NOT NULL DEFAULT 20,
    status       TEXT    NOT NULL DEFAULT 'NEW',   -- NEW, RUNNING, PAUSED, DONE, FAILED
    created_at   TEXT    NOT NULL,
    finished_at  TEXT,
    output_dir   TEXT
);

CREATE TABLE IF NOT EXISTS pages (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    task_id          INTEGER NOT NULL REFERENCES crawl_tasks(id) ON DELETE CASCADE,
    site_id          INTEGER NOT NULL REFERENCES sites(id),
    url              TEXT    NOT NULL,
    title            TEXT,
    depth            INTEGER NOT NULL,
    status_code      INTEGER,
    size_bytes       INTEGER,
    removed_elements INTEGER NOT NULL DEFAULT 0,
    saved_path       TEXT,
    fetched_at       TEXT    NOT NULL,
    node             TEXT    NOT NULL DEFAULT 'local',
    UNIQUE (task_id, url)
);

CREATE TABLE IF NOT EXISTS page_metadata (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    page_id  INTEGER NOT NULL REFERENCES pages(id) ON DELETE CASCADE,
    name     TEXT    NOT NULL,
    value    TEXT
);

CREATE TABLE IF NOT EXISTS links (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    from_page_id  INTEGER NOT NULL REFERENCES pages(id) ON DELETE CASCADE,
    to_url        TEXT    NOT NULL,
    anchor_text   TEXT,
    is_internal   INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS term_matches (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    page_id   INTEGER NOT NULL REFERENCES pages(id) ON DELETE CASCADE,
    term      TEXT    NOT NULL,
    snippet   TEXT    NOT NULL,
    position  INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS crawl_snapshots (          -- знімки стану (шаблон Memento)
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    task_id     INTEGER NOT NULL REFERENCES crawl_tasks(id) ON DELETE CASCADE,
    pages_done  INTEGER NOT NULL,
    queue_size  INTEGER NOT NULL,
    created_at  TEXT    NOT NULL,
    state       TEXT    NOT NULL                       -- серіалізований стан CrawlSession (JSON)
);

CREATE TABLE IF NOT EXISTS peers (                    -- відомі вузли P2P-мережі
    node_id     TEXT    PRIMARY KEY,
    address     TEXT    NOT NULL,
    alive       INTEGER NOT NULL DEFAULT 1,
    last_seen   TEXT,
    pages_done  INTEGER NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS ix_pages_task   ON pages(task_id);
CREATE INDEX IF NOT EXISTS ix_matches_page ON term_matches(page_id);
CREATE INDEX IF NOT EXISTS ix_links_page   ON links(from_page_id);
