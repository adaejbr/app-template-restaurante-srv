package com.ada.erp.shared.auditoria;

/** Acoes canonicas registradas no log de auditoria. */
public enum AuditAction {
    FUNCIONARIO_CRIAR,
    FUNCIONARIO_ATUALIZAR,
    PASSWORD_CHANGE,
    PERMISSAO_CRIAR,
    PERMISSAO_ATUALIZAR,
    PERMISSAO_EXCLUIR,
    CARGO_CRIAR,
    CARGO_ATUALIZAR,
    CARGO_DESATIVAR,
    CARGO_PERMISSOES_ATUALIZAR
}
