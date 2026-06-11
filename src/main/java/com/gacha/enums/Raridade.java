package com.gacha.enums;

/**
 * Enum que representa as raridades possíveis de um personagem,
 * com suas respectivas probabilidades de sorteio.
 */
public enum Raridade {

    COMUM("Comum", 70),
    RARO("Raro", 25),
    LENDARIO("Lendário", 5);

    private final String descricao;
    private final int probabilidade;

    Raridade(String descricao, int probabilidade) {
        this.descricao = descricao;
        this.probabilidade = probabilidade;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getProbabilidade() {
        return probabilidade;
    }
}
