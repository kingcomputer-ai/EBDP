-- Preserve the existing users.id primary key because production tables
-- already reference it. Add the current application's columns alongside the
-- legacy columns, then backfill without deleting existing account records.

ALTER TABLE public.users
    ADD COLUMN IF NOT EXISTS role_id BIGINT,
    ADD COLUMN IF NOT EXISTS full_name VARCHAR(120),
    ADD COLUMN IF NOT EXISTS email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS account_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP(6) WITHOUT TIME ZONE;

-- The legacy schema requires username, but the current application does not use it.
-- Keep all existing values while allowing new application-created users to omit it.
ALTER TABLE public.users ALTER COLUMN username DROP NOT NULL;

-- Google-only accounts are allowed to have no local password.
ALTER TABLE public.users ALTER COLUMN password_hash DROP NOT NULL;

UPDATE public.users
SET full_name = COALESCE(NULLIF(BTRIM(username), ''), 'Legacy User ' || id::TEXT)
WHERE full_name IS NULL;

UPDATE public.users
SET phone = 'Not provided'
WHERE phone IS NULL;

UPDATE public.users
SET created_at = COALESCE(created_at, CURRENT_TIMESTAMP),
    updated_at = COALESCE(updated_at, created_at, CURRENT_TIMESTAMP);

UPDATE public.users
SET account_status = CASE WHEN enabled THEN 'ACTIVE' ELSE 'SUSPENDED' END
WHERE account_status IS NULL OR account_status NOT IN ('ACTIVE', 'SUSPENDED');

-- Keep legacy OWNER accounts distinct from the privileged PLATFORM_OWNER role.
INSERT INTO public.roles (role_name)
SELECT role_name
FROM (VALUES ('CUSTOMER'), ('TECHNICIAN'), ('ADMIN'), ('OWNER'), ('PLATFORM_OWNER')) AS required(role_name)
WHERE NOT EXISTS (
    SELECT 1 FROM public.roles existing WHERE existing.role_name = required.role_name
);

-- Map each existing legacy role to its equivalent normalized role row.
UPDATE public.users u
SET role_id = r.role_id
FROM public.roles r
WHERE r.role_name = UPPER(u.role)
  AND u.role_id IS NULL;

-- Do not silently grant an unexpected legacy role a different permission set.
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM public.users WHERE role_id IS NULL) THEN
        RAISE EXCEPTION 'EBDP migration stopped: one or more users have an unmapped legacy role';
    END IF;
END $$;

-- Remove only CHECK constraints that constrain the legacy role column; the
-- normalized role_id foreign key becomes the authoritative role reference.
DO $$
DECLARE constraint_row RECORD;
BEGIN
    FOR constraint_row IN
        SELECT c.conname
        FROM pg_constraint c
        JOIN pg_class t ON t.oid = c.conrelid
        JOIN pg_namespace n ON n.oid = t.relnamespace
        JOIN pg_attribute a ON a.attrelid = t.oid AND a.attnum = ANY(c.conkey)
        WHERE n.nspname = 'public'
          AND t.relname = 'users'
          AND c.contype = 'c'
          AND a.attname = 'role'
    LOOP
        EXECUTE format('ALTER TABLE public.users DROP CONSTRAINT %I', constraint_row.conname);
    END LOOP;
END $$;

ALTER TABLE public.users
    ALTER COLUMN created_at SET NOT NULL,
    ALTER COLUMN updated_at SET NOT NULL,
    ALTER COLUMN full_name SET NOT NULL,
    ALTER COLUMN phone SET NOT NULL,
    ALTER COLUMN role_id SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'fk_users_role_id'
          AND conrelid = 'public.users'::regclass
    ) THEN
        ALTER TABLE public.users
            ADD CONSTRAINT fk_users_role_id
            FOREIGN KEY (role_id) REFERENCES public.roles(role_id);
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_users_role_id ON public.users(role_id);
