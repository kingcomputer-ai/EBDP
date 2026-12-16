-- Add review moderation state expected by the current Review JPA entity.
-- Existing reviews remain publicly visible unless explicitly moderated.
ALTER TABLE public.reviews
    ADD COLUMN IF NOT EXISTS moderation_status VARCHAR(20);

UPDATE public.reviews
SET moderation_status = 'VISIBLE'
WHERE moderation_status IS NULL;

ALTER TABLE public.reviews
    ALTER COLUMN moderation_status SET DEFAULT 'VISIBLE',
    ALTER COLUMN moderation_status SET NOT NULL;
