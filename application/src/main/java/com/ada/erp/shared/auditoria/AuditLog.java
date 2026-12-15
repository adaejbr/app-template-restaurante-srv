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
    @Index(name = "idx_audit_log_usuario", columnList = "usuario"),
    @Index(name = "idx_audit_log_usuario_id", columnList = "usuario_id")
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

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(length = 100)
    private String usuario;

    @Column(length = 45)
    private String ip;

    @Column(name = "timestamp", nullable = false, updatable = false)
    private LocalDateTime timestamp;

    protected AuditLog() {
    }

    public AuditLog(String acao, String entidade, Long entidadeId, String usuario) {
        this(acao, entidade, entidadeId, null, usuario, null);
    }

    public AuditLog(String acao, String entidade, Long entidadeId, Long usuarioId, String usuario, String ip) {
        this.acao = Objects.requireNonNull(acao);
        this.entidade = Objects.requireNonNull(entidade);
        this.entidadeId = entidadeId;
        this.usuarioId = usuarioId;
        this.usuario = usuario;
        this.ip = ip;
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

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getIp() {
        return ip;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
