package com.gacha.enums;

/**
 * Tipos de caixas (loot boxes) disponíveis e seus custos em gemas.
 * Quanto mais cara a caixa, melhores as probabilidades de recompensa.
 */
public enum TipoCaixa {

    COMUM("Caixa Comum", 15),
    PREMIUM("Caixa Premium", 50),
    EPICA("Caixa Épica", 100),
    LENDARIA("Caixa Lendária", 250);

    private final String nome;
    private final int custo;

    TipoCaixa(String nome, int custo) {
        this.nome = nome;
        this.custo = custo;
    }

    public String getNome() {
        return nome;
    }

    public int getCusto() {
        return custo;
    }
}
