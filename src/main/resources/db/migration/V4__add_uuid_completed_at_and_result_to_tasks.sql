-- Script for add new columns in table
ALTER TABLE tasks ADD COLUMN task_uuid UUID DEFAULT gen_random_uuid() UNIQUE NOT NULL;
ALTER TABLE tasks ADD COLUMN completed_at TIMESTAMP;
ALTER TABLE tasks ADD COLUMN result JSONB;

CREATE INDEX idx_tasks_uuid ON tasks(task_uuid);