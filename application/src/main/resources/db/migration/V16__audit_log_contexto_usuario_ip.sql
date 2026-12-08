-- AUDIT-02: contexto de autoria e origem para o log de auditoria.
ALTER TABLE audit_log
    ADD COLUMN usuario_id BIGINT NULL,
    ADD COLUMN ip VARCHAR(45) NULL,
    ADD INDEX idx_audit_log_usuario_id (usuario_id);
