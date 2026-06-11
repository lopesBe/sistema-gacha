package com.gacha.model;

import com.gacha.enums.Raridade;

/**
 * Registro de uma recompensa obtida: o que foi, de qual caixa e quando.
 */
public class RegistroHistorico {

    private final long data;
    private final String caixa;
    private final String descricao;
    private final Raridade raridade;

    public RegistroHistorico(long data, String caixa, String descricao, Raridade raridade) {
        this.data = data;
        this.caixa = caixa;
        this.descricao = descricao;
        this.raridade = raridade;
    }

    public long getData() {
        return data;
    }

    public String getCaixa() {
        return caixa;
    }

    public String getDescricao() {
        return descricao;
    }

    public Raridade getRaridade() {
        return raridade;
    }
}
