-- Upgrade legacy SVG category placeholders to real workshop photographs.
UPDATE public.repair_categories
SET image_url = '/images/cat-electrical.jpg'
WHERE image_url = '/images/cat-electrical.svg';

UPDATE public.repair_categories
SET image_url = '/images/cat-furniture.jpg'
WHERE image_url = '/images/cat-furniture.svg';

UPDATE public.repair_categories
SET image_url = '/images/cat-other.jpg'
WHERE image_url = '/images/cat-other.svg';
