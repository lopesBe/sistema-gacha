package com.gacha.model;

import com.gacha.enums.Raridade;

/**
 * Resultado da abertura de uma caixa: moedas ou um item (novo ou duplicata).
 */
public class Recompensa {

    private final String tipo;
    private final String descricao;
    private final Raridade raridade;
    private final int quantidadeMoedas;
    private final Item item;
    private final boolean novo;

    private Recompensa(String tipo, String descricao, Raridade raridade,
                       int quantidadeMoedas, Item item, boolean novo) {
        this.tipo = tipo;
        this.descricao = descricao;
        this.raridade = raridade;
        this.quantidadeMoedas = quantidadeMoedas;
        this.item = item;
        this.novo = novo;
    }

    public static Recompensa deMoedas(int quantidade, Raridade raridade) {
        return new Recompensa("MOEDAS", quantidade + " moedas", raridade, quantidade, null, false);
    }

    public static Recompensa deItem(Item item, boolean novo) {
        return new Recompensa("ITEM", item.getNome(), item.getRaridade(), 0, item, novo);
    }

    public String getTipo() {
        return tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public Raridade getRaridade() {
        return raridade;
    }

    public int getQuantidadeMoedas() {
        return quantidadeMoedas;
    }

    public Item getItem() {
        return item;
    }

    public boolean isNovo() {
        return novo;
    }
}
