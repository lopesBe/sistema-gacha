package com.gacha.exception;

/**
 * Exceção base para erros relacionados ao inventário.
 */
public class InventarioException extends Exception {

    public InventarioException(String mensagem) {
        super(mensagem);
    }
}
