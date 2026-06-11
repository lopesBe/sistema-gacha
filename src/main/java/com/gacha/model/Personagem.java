package com.gacha.model;

import com.gacha.enums.Raridade;
import com.gacha.interfaces.Invocavel;

/**
 * Classe abstrata dos personagens. Herda de Item (nome, raridade, quantidade)
 * e implementa a interface Invocavel.
 */
public abstract class Personagem extends Item implements Invocavel {

    private String classe;

    protected Personagem(String nome, Raridade raridade, String classe) {
        super(nome, raridade, "Personagem");
        this.classe = classe;
    }

    @Override
    public void invocar() {
        System.out.println("✨ Invocando " + getNome() + " (" + getRaridade().getDescricao() + ")...");
    }

    public String getClasse() {
        return classe;
    }

    public void setClasse(String classe) {
        this.classe = classe;
    }
}
