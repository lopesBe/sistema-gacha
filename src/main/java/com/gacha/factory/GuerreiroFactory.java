package com.gacha.factory;

import com.gacha.enums.Raridade;
import com.gacha.model.Guerreiro;
import com.gacha.model.Personagem;

/**
 * Fábrica concreta que cria personagens do tipo Guerreiro.
 */
public class GuerreiroFactory extends PersonagemFactory {

    public GuerreiroFactory(String nome, Raridade raridade) {
        super(nome, raridade);
    }

    @Override
    public Personagem criarPersonagem() {
        return new Guerreiro(getNome(), getRaridade());
    }
}
