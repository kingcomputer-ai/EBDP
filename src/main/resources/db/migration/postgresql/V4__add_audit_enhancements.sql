-- Additive schema enhancements from end-to-end EBDP audit:
-- technician verification documents, repair request problem images,
-- and estimate completion time.
ALTER TABLE public.technicians
    ADD COLUMN IF NOT EXISTS verification_document_path VARCHAR(500);

ALTER TABLE public.repair_requests
    ADD COLUMN IF NOT EXISTS problem_image_path VARCHAR(500);

ALTER TABLE public.cost_estimates
    ADD COLUMN IF NOT EXISTS estimated_completion_time VARCHAR(120);

