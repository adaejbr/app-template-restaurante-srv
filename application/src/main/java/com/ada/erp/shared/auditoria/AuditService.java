package com.ada.erp.shared.auditoria;

import com.app.restaurante.srv.application.security.CustomUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * API central de auditoria.
 *
 * <p>Registra em transacao REQUIRED (padrao): o log participa da mesma transacao da escrita
 * de negocio. A decisao prioriza consistencia — uma operacao sem rastro nao deve ser
 * confirmada, e um rastro sem operacao tambem nao.</p>
 */
@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public AuditLog log(AuditAction acao, String entidade, Long entidadeId) {
        return log(acao.name(), entidade, entidadeId);
    }

    @Transactional
    public AuditLog log(String acao, String entidade, Long entidadeId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long usuarioId = extrairUsuarioId(authentication);
        String usuario = extrairUsuario(authentication);
        String ip = extrairIp();
        return auditLogRepository.save(new AuditLog(acao, entidade, entidadeId, usuarioId, usuario, ip));
    }

    private Long extrairUsuarioId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails userDetails
                && userDetails.getFuncionario() != null) {
            Integer id = userDetails.getFuncionario().getId();
            return id == null ? null : id.longValue();
        }
        return null;
    }

    private String extrairUsuario(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        return authentication.getName();
    }

    private String extrairIp() {
        return requestAtual()
                .map(this::extrairIp)
                .orElse(null);
    }

    private String extrairIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            String primeiro = forwarded.split(",")[0].trim();
            if (!primeiro.isEmpty()) {
                return primeiro;
            }
        }
        String remoteAddr = request.getRemoteAddr();
        return (remoteAddr == null || remoteAddr.isBlank()) ? null : remoteAddr;
    }

    private Optional<HttpServletRequest> requestAtual() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            return Optional.of(servletAttributes.getRequest());
        }
        return Optional.empty();
    }
}
