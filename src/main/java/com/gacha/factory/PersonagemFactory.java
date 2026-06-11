package com.gacha.factory;

import com.gacha.enums.Raridade;
import com.gacha.model.Personagem;

/**
 * Padrão FACTORY METHOD.
 * Define o método de fabricação criarPersonagem(), implementado
 * pelas fábricas concretas (GuerreiroFactory, MagoFactory, ArqueiroFactory).
 */
public abstract class PersonagemFactory {

    private final String nome;
    private final Raridade raridade;

    protected PersonagemFactory(String nome, Raridade raridade) {
        this.nome = nome;
        this.raridade = raridade;
    }

    /**
     * Factory Method: cada subclasse decide qual tipo concreto
     * de Personagem será instanciado.
     */
    public abstract Personagem criarPersonagem();

    protected String getNome() {
        return nome;
    }

    protected Raridade getRaridade() {
        return raridade;
    }
}
