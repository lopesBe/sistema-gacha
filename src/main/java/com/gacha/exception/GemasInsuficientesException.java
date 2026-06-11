package com.gacha.exception;

/**
 * Lançada quando o jogador tenta abrir uma caixa sem gemas suficientes.
 * Protege a economia: nenhuma caixa abre sem pagamento.
 */
public class GemasInsuficientesException extends Exception {

    public GemasInsuficientesException(String mensagem) {
        super(mensagem);
    }
}
