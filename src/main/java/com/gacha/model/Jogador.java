package com.gacha.model;

import com.gacha.exception.GemasInsuficientesException;

/**
 * Estado econômico do jogador: gemas, moedas e controle da recompensa diária.
 */
public class Jogador {

    public static final int GEMAS_INICIAIS = 45;
    public static final int RECOMPENSA_DIARIA = 45;
    /** Taxa de câmbio: 5 moedas = 1 gema. */
    public static final int TAXA_CAMBIO = 5;

    private int gemas;
    private int moedas;
    private long ultimoResgateDiario;

    public Jogador() {
        this.gemas = GEMAS_INICIAIS;
        this.moedas = 0;
        this.ultimoResgateDiario = 0L;
    }

    /**
     * Desconta gemas imediatamente. Lança exceção se o saldo for insuficiente,
     * impedindo a ação antes de qualquer alteração de estado.
     */
    public void gastarGemas(int quantidade) throws GemasInsuficientesException {
        if (quantidade > gemas) {
            throw new GemasInsuficientesException(
                    "Gemas insuficientes! Necessário: " + quantidade
                            + " gemas, saldo atual: " + gemas + ".");
        }
        this.gemas -= quantidade;
    }

    public void adicionarGemas(int quantidade) {
        this.gemas += quantidade;
    }

    public void adicionarMoedas(int quantidade) {
        this.moedas += quantidade;
    }

    public int getGemas() {
        return gemas;
    }

    public void setGemas(int gemas) {
        this.gemas = gemas;
    }

    public int getMoedas() {
        return moedas;
    }

    public void setMoedas(int moedas) {
        this.moedas = moedas;
    }

    public long getUltimoResgateDiario() {
        return ultimoResgateDiario;
    }

    public void setUltimoResgateDiario(long ultimoResgateDiario) {
        this.ultimoResgateDiario = ultimoResgateDiario;
    }
}
