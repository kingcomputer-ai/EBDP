-- Add the repair-request link expected by the current Review entity.
-- Keep existing legacy reviews intact; old rows remain unlinked until matched.
ALTER TABLE public.reviews
    ADD COLUMN IF NOT EXISTS request_id BIGINT;

-- Enforce one review per linked repair request without blocking legacy NULL rows.
CREATE UNIQUE INDEX IF NOT EXISTS uq_reviews_request_id
    ON public.reviews(request_id)
    WHERE request_id IS NOT NULL;

-- Older production schemas may not have a unique key on repair_requests.request_id.
-- Add the key and FK only when the existing data permits it; never fail startup
-- merely because legacy request IDs are duplicated.
DO $$
BEGIN
    IF to_regclass('public.repair_requests') IS NOT NULL
       AND NOT EXISTS (
           SELECT 1
           FROM pg_constraint
           WHERE conrelid = 'public.reviews'::regclass
             AND conname = 'fk_reviews_request_id'
       )
       AND NOT EXISTS (
           SELECT 1
           FROM public.repair_requests
           WHERE request_id IS NOT NULL
           GROUP BY request_id
           HAVING COUNT(*) > 1
       ) THEN

        IF NOT EXISTS (
            SELECT 1
            FROM pg_index i
            JOIN pg_attribute a
              ON a.attrelid = i.indrelid
             AND a.attnum = ANY(i.indkey)
            WHERE i.indrelid = 'public.repair_requests'::regclass
              AND i.indisunique
              AND i.indisvalid
              AND a.attname = 'request_id'
              AND i.indnkeyatts = 1
        ) THEN
            CREATE UNIQUE INDEX IF NOT EXISTS uq_repair_requests_request_id
                ON public.repair_requests(request_id);
        END IF;

        ALTER TABLE public.reviews
            ADD CONSTRAINT fk_reviews_request_id
            FOREIGN KEY (request_id)
            REFERENCES public.repair_requests(request_id)
            ON DELETE SET NULL;
    END IF;
END $$;
