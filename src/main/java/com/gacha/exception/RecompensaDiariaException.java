package com.gacha.exception;

/**
 * Lançada quando o jogador tenta resgatar a recompensa diária
 * antes de completar o intervalo de 24 horas.
 */
public class RecompensaDiariaException extends Exception {

    private final long tempoRestanteMs;

    public RecompensaDiariaException(String mensagem, long tempoRestanteMs) {
        super(mensagem);
        this.tempoRestanteMs = tempoRestanteMs;
    }

    public long getTempoRestanteMs() {
        return tempoRestanteMs;
    }
}
