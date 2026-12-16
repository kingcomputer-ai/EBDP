-- Add the repair-request link expected by the current Review entity.
-- Keep existing legacy reviews intact; old rows remain unlinked until matched.
ALTER TABLE public.reviews
    ADD COLUMN IF NOT EXISTS request_id BIGINT;

-- Enforce one review per linked repair request without blocking legacy NULL rows.
CREATE UNIQUE INDEX IF NOT EXISTS uq_reviews_request_id
    ON public.reviews(request_id)
    WHERE request_id IS NOT NULL;

-- Add the FK only when the target table and expected key exist.
DO $$
BEGIN
    IF to_regclass('public.repair_requests') IS NOT NULL
       AND NOT EXISTS (
           SELECT 1 FROM pg_constraint
           WHERE conrelid = 'public.reviews'::regclass
             AND conname = 'fk_reviews_request_id'
       ) THEN
        ALTER TABLE public.reviews
            ADD CONSTRAINT fk_reviews_request_id
            FOREIGN KEY (request_id)
            REFERENCES public.repair_requests(request_id)
            ON DELETE SET NULL;
    END IF;
END $$;
