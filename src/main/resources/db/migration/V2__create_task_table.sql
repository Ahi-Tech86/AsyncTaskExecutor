-- Table creation script
CREATE TABLE tasks (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    type VARCHAR(50) NOT NULL,
    params JSONB NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Index creation script for users reference
CREATE INDEX idx_tasks_user_id ON tasks(user_id);

-- Index creation script for searching tasks by status
CREATE INDEX idx_tasks_status ON tasks(status);