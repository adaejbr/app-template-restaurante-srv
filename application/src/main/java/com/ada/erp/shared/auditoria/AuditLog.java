package com.ada.erp.shared.auditoria;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.Objects;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "audit_log", indexes = {
    @Index(name = "idx_audit_log_timestamp", columnList = "timestamp"),
    @Index(name = "idx_audit_log_entidade", columnList = "entidade"),
    @Index(name = "idx_audit_log_usuario", columnList = "usuario")
})
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String acao;

    @Column(nullable = false, length = 100)
    private String entidade;

    @Column(name = "entidade_id")
    private Long entidadeId;

    @Column(length = 100)
    private String usuario;

    @Column(name = "timestamp", nullable = false, updatable = false)
    private LocalDateTime timestamp;

    protected AuditLog() {
    }

    public AuditLog(String acao, String entidade, Long entidadeId, String usuario) {
        this.acao = Objects.requireNonNull(acao);
        this.entidade = Objects.requireNonNull(entidade);
        this.entidadeId = entidadeId;
        this.usuario = usuario;
    }

    @PrePersist
    protected void definirTimestamp() {
        timestamp = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getAcao() {
        return acao;
    }

    public String getEntidade() {
        return entidade;
    }

    public Long getEntidadeId() {
        return entidadeId;
    }

    public String getUsuario() {
        return usuario;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
