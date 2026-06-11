package com.gacha.exception;

/**
 * Lançada quando uma invocação não pode ser realizada
 * (ex.: raridade inválida ou falha interna no sorteio).
 */
public class InvocacaoInvalidaException extends Exception {

    public InvocacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
