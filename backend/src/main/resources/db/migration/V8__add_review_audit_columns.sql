-- Review extends BaseEntity, so it must include the same actor audit columns.
-- This additive migration preserves installations that already ran V1.
ALTER TABLE reviews
    ADD COLUMN created_by UUID,
    ADD COLUMN updated_by UUID;
