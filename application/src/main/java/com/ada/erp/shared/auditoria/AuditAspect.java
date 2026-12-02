package com.ada.erp.shared.auditoria;

import java.lang.reflect.Method;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Persiste auditoria para metodos anotados com {@link Auditable}, somente apos sucesso. */
@Aspect
@Component
public class AuditAspect {

    private static final Logger LOG = LoggerFactory.getLogger(AuditAspect.class);
    private final AuditLogRepository auditLogRepository;

    public AuditAspect(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Around("@annotation(auditable)")
    public Object registrar(ProceedingJoinPoint joinPoint, Auditable auditable) throws Throwable {
        Object resultado = joinPoint.proceed();
        String acao = auditable.acao().isBlank()
                ? joinPoint.getSignature().toShortString()
                : auditable.acao();
        Long entidadeId = extrairId(resultado);
        if (entidadeId == null) {
            entidadeId = extrairId(joinPoint.getArgs());
        }
        String usuario = usuarioAtual();
        auditLogRepository.save(new AuditLog(acao, auditable.entidade(), entidadeId, usuario));
        LOG.info("auditoria acao={} entidade={} entidadeId={} usuario={}",
                acao, auditable.entidade(), entidadeId, usuario);
        return resultado;
    }

    private Long extrairId(Object resultado) {
        if (resultado == null) {
            return null;
        }
        for (String nome : List.of("getId", "id")) {
            try {
                Method metodo = resultado.getClass().getMethod(nome);
                Object id = metodo.invoke(resultado);
                if (id instanceof Number number) {
                    return number.longValue();
                }
            } catch (ReflectiveOperationException exception) {
                // Tenta o proximo nome de acesso ao id.
            }
        }
        if (resultado instanceof Number number) {
            return number.longValue();
        }
        return null;
    }

    private Long extrairId(Object[] argumentos) {
        for (Object argumento : argumentos) {
            Long id = extrairId(argumento);
            if (id != null) {
                return id;
            }
        }
        return null;
    }

    private String usuarioAtual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        return authentication.getName();
    }
}
