CREATE TABLE audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    acao VARCHAR(100) NOT NULL,
    entidade VARCHAR(100) NOT NULL,
    entidade_id BIGINT,
    usuario VARCHAR(100),
    `timestamp` DATETIME(6) NOT NULL,
    INDEX idx_audit_log_timestamp (`timestamp`),
    INDEX idx_audit_log_entidade (entidade),
    INDEX idx_audit_log_usuario (usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
