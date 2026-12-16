-- Align the legacy Render PostgreSQL users table with the current JPA model.
-- This migration is additive: it preserves users.id and all existing foreign keys.

ALTER TABLE public.users
    ADD COLUMN IF NOT EXISTS role_id BIGINT,
    ADD COLUMN IF NOT EXISTS full_name VARCHAR(120),
    ADD COLUMN IF NOT EXISTS email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS account_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP(6) WITHOUT TIME ZONE;

-- Keep legacy username values and derive a display name only where missing.
UPDATE public.users
SET full_name = COALESCE(NULLIF(BTRIM(username), ''), 'Legacy User ' || id::TEXT)
WHERE full_name IS NULL OR BTRIM(full_name) = '';

UPDATE public.users
SET created_at = COALESCE(created_at, CURRENT_TIMESTAMP),
    updated_at = COALESCE(updated_at, created_at, CURRENT_TIMESTAMP);

UPDATE public.users
SET account_status = CASE WHEN enabled THEN 'ACTIVE' ELSE 'SUSPENDED' END;

-- Align the legacy roles check constraint with the application's complete RoleName enum.
DO $$
DECLARE constraint_record RECORD;
BEGIN
    FOR constraint_record IN
        SELECT conname
        FROM pg_constraint
        WHERE conrelid = 'public.roles'::regclass
          AND contype = 'c'
          AND pg_get_constraintdef(oid) ILIKE '%role_name%'
    LOOP
        EXECUTE format('ALTER TABLE public.roles DROP CONSTRAINT %I', constraint_record.conname);
    END LOOP;
END $$;

ALTER TABLE public.roles
    ADD CONSTRAINT roles_role_name_check
    CHECK (role_name IN ('CUSTOMER', 'TECHNICIAN', 'ADMIN', 'OWNER', 'PLATFORM_OWNER'));

-- Preserve the distinct business OWNER and platform PLATFORM_OWNER roles.
INSERT INTO public.roles (role_name)
SELECT required.role_name
FROM (VALUES ('CUSTOMER'), ('TECHNICIAN'), ('ADMIN'), ('OWNER'), ('PLATFORM_OWNER')) AS required(role_name)
WHERE NOT EXISTS (
    SELECT 1 FROM public.roles existing WHERE existing.role_name = required.role_name
);

UPDATE public.users u
SET role_id = r.role_id
FROM public.roles r
WHERE r.role_name = UPPER(BTRIM(u.role))
  AND u.role_id IS NULL;

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM public.users WHERE role_id IS NULL) THEN
        RAISE EXCEPTION 'EBDP migration stopped: one or more users have an unmapped legacy role';
    END IF;
END $$;

-- The legacy role check excludes valid application roles such as TECHNICIAN.
DO $$
DECLARE constraint_record RECORD;
BEGIN
    FOR constraint_record IN
        SELECT conname
        FROM pg_constraint
        WHERE conrelid = 'public.users'::regclass
          AND contype = 'c'
          AND pg_get_constraintdef(oid) ILIKE '%role%'
    LOOP
        EXECUTE format('ALTER TABLE public.users DROP CONSTRAINT %I', constraint_record.conname);
    END LOOP;
END $$;

-- OAuth-only accounts have no local password; username remains populated by the entity.
ALTER TABLE public.users
    ALTER COLUMN password_hash DROP NOT NULL,
    ALTER COLUMN created_at SET NOT NULL,
    ALTER COLUMN updated_at SET NOT NULL,
    ALTER COLUMN full_name SET NOT NULL,
    ALTER COLUMN role_id SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conrelid = 'public.users'::regclass
          AND conname = 'fk_users_role_id'
    ) THEN
        ALTER TABLE public.users
            ADD CONSTRAINT fk_users_role_id
            FOREIGN KEY (role_id) REFERENCES public.roles(role_id);
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_users_role_id ON public.users(role_id);
