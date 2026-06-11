package com.gacha.model;

import com.gacha.enums.Raridade;

/**
 * Personagem do tipo Mago. Sobrescreve exibirInfo() (polimorfismo).
 */
public class Mago extends Personagem {

    public Mago(String nome, Raridade raridade) {
        super(nome, raridade, "Mago");
    }

    @Override
    public void exibirInfo() {
        System.out.println("🔮 [MAGO] " + obterDescricao()
                + " | Conjura feitiços arcanos devastadores com seu cajado.");
    }
}
