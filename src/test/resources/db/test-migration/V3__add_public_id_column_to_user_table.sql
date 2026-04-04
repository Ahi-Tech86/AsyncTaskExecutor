-- Script for add new columns in table
ALTER TABLE app_user ADD COLUMN public_id UUID DEFAULT RANDOM_UUID() UNIQUE;

CREATE INDEX IF NOT EXISTS idx_app_user_public_id ON app_user(public_id);