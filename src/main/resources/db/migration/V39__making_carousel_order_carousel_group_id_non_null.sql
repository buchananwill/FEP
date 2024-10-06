ALTER TABLE carousel_order
    ALTER COLUMN carousel_group_id SET NOT NULL;

alter table public.carousel_order
    drop constraint uc_carouselorder;

