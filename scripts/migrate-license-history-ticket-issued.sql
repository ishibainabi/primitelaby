-- Разрешить статус TICKET_ISSUED в license_history (иначе POST /licenses/ticket → 409).
-- Hibernate ddl-auto=update не обновляет CHECK-ограничения.
ALTER TABLE license_history DROP CONSTRAINT IF EXISTS license_history_status_check;

ALTER TABLE license_history ADD CONSTRAINT license_history_status_check
    CHECK (status IN ('CREATED', 'ACTIVATED', 'EXTENDED', 'CHECKED', 'TICKET_ISSUED'));
