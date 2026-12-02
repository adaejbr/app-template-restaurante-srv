package com.app.restaurante.srv.application.exception;

import com.ada.erp.shared.exception.ResourceNotFoundException;

public class CidadeNaoEncontradaException extends ResourceNotFoundException {

    public CidadeNaoEncontradaException() {
        super("cidade.nao.encontrada");
    }
}
