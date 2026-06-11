package com.gacha.enums;

/**
 * Sistema padronizado de raridades para todos os itens (personagens e skins),
 * com cor de exibição e valor de venda em gemas.
 * Os valores de venda podem ser ajustados aqui sem alterar a lógica principal.
 */
public enum Raridade {

    COMUM("Comum", "#9aa7b0", 8),
    INCOMUM("Incomum", "#4cd964", 18),
    RARO("Raro", "#4aa3ff", 30),
    EPICO("Épico", "#b36bff", 60),
    LENDARIO("Lendário", "#f5c542", 120),
    EXCLUSIVO("Exclusivo", "#ff4d4d", 250);

    private final String descricao;
    private final String cor;
    private final int valorVenda;

    Raridade(String descricao, String cor, int valorVenda) {
        this.descricao = descricao;
        this.cor = cor;
        this.valorVenda = valorVenda;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCor() {
        return cor;
    }

    public int getValorVenda() {
        return valorVenda;
    }
}
