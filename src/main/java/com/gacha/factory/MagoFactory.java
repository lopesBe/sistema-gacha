package com.gacha.factory;

import com.gacha.enums.Raridade;
import com.gacha.model.Mago;
import com.gacha.model.Personagem;

/**
 * Fábrica concreta que cria personagens do tipo Mago.
 */
public class MagoFactory extends PersonagemFactory {

    public MagoFactory(String nome, Raridade raridade) {
        super(nome, raridade);
    }

    @Override
    public Personagem criarPersonagem() {
        return new Mago(getNome(), getRaridade());
    }
}
