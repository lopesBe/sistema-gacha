package com.gacha.model;

import com.gacha.enums.Raridade;

/**
 * Personagem do tipo Guerreiro. Sobrescreve exibirInfo() (polimorfismo).
 */
public class Guerreiro extends Personagem {

    public Guerreiro(String nome, Raridade raridade) {
        super(nome, raridade, "Guerreiro");
    }

    @Override
    public void exibirInfo() {
        System.out.println("🗡️ [GUERREIRO] " + obterDescricao()
                + " | Especialista em combate corpo a corpo com espada e escudo.");
    }
}
