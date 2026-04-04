-- Script for add new columns in table
ALTER TABLE app_user ADD COLUMN public_id UUID DEFAULT gen_random_uuid() UNIQUE NOT NULL;

CREATE INDEX idx_app_user_public_id ON app_user(public_id);