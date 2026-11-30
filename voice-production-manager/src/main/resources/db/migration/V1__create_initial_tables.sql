
CREATE TABLE projects (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE actors (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    phone VARCHAR(30),
    email VARCHAR(150),
    notes TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE characters (
    id BIGSERIAL PRIMARY KEY,
    project_id BIGINT NOT NULL REFERENCES projects(id),
    name VARCHAR(150) NOT NULL,
    description TEXT
);

CREATE TABLE character_assignments (
    id BIGSERIAL PRIMARY KEY,
    actor_id BIGINT NOT NULL REFERENCES actors(id),
    character_id BIGINT NOT NULL REFERENCES characters(id),
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(actor_id, character_id)
);

CREATE TABLE dialogue_lines (
    id BIGSERIAL PRIMARY KEY,
    character_id BIGINT NOT NULL REFERENCES characters(id),
    code VARCHAR(50),
    text TEXT NOT NULL,
    sort_order INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE tasks (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    actor_id BIGINT REFERENCES actors(id),
    status VARCHAR(30) NOT NULL DEFAULT 'CREATED',
    due_date DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE task_dialogue (
    task_id BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    dialogue_line_id BIGINT NOT NULL REFERENCES dialogue_lines(id),
    PRIMARY KEY (task_id, dialogue_line_id)
);

CREATE TABLE recordings (
    id BIGSERIAL PRIMARY KEY,
    task_id BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    dialogue_line_id BIGINT NOT NULL REFERENCES dialogue_lines(id),
    take_number INTEGER NOT NULL DEFAULT 1,
    status VARCHAR(30) NOT NULL DEFAULT 'RECORDED',
    recorded_at TIMESTAMP,
    duration_seconds INTEGER,
    notes TEXT,
    UNIQUE(task_id, dialogue_line_id, take_number)
);
