-- После переноса срока и владельца на активацию (create без ending_date и owner).
-- Hibernate ddl-auto=update не снимает NOT NULL с уже созданных колонок.

ALTER TABLE license ALTER COLUMN ending_date DROP NOT NULL;
ALTER TABLE license ALTER COLUMN owner_id DROP NOT NULL;
