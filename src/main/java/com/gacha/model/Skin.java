package com.gacha.model;

import com.gacha.enums.Raridade;

/**
 * Item cosmético colecionável obtido nas caixas.
 */
public class Skin extends Item {

    public Skin(String nome, Raridade raridade) {
        super(nome, raridade, "Skin");
    }

    @Override
    public void exibirInfo() {
        System.out.println("🎨 [SKIN] " + obterDescricao() + " | Aparência cosmética colecionável.");
    }
}
