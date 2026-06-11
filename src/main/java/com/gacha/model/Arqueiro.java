package com.gacha.model;

import com.gacha.enums.Raridade;

/**
 * Personagem do tipo Arqueiro. Sobrescreve exibirInfo() (polimorfismo).
 */
public class Arqueiro extends Personagem {

    public Arqueiro(String nome, Raridade raridade) {
        super(nome, raridade, "Arqueiro");
    }

    @Override
    public void exibirInfo() {
        System.out.println("🏹 [ARQUEIRO] " + obterDescricao()
                + " | Ataca à distância com precisão letal.");
    }
}
