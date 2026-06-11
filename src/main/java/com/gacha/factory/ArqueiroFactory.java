package com.gacha.factory;

import com.gacha.enums.Raridade;
import com.gacha.model.Arqueiro;
import com.gacha.model.Personagem;

/**
 * Fábrica concreta que cria personagens do tipo Arqueiro.
 */
public class ArqueiroFactory extends PersonagemFactory {

    public ArqueiroFactory(String nome, Raridade raridade) {
        super(nome, raridade);
    }

    @Override
    public Personagem criarPersonagem() {
        return new Arqueiro(getNome(), getRaridade());
    }
}
