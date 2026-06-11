package com.gacha.model;

/**
 * Representa o resultado de uma invocação:
 * o personagem obtido e se ele é novo ou uma duplicata
 * (que teve a constelação incrementada).
 */
public class ResultadoInvocacao {

    private final Personagem personagem;
    private final boolean novo;

    public ResultadoInvocacao(Personagem personagem, boolean novo) {
        this.personagem = personagem;
        this.novo = novo;
    }

    public Personagem getPersonagem() {
        return personagem;
    }

    public boolean isNovo() {
        return novo;
    }

    public String getMensagem() {
        if (novo) {
            return "Novo personagem adicionado ao inventário!";
        }
        return "Personagem duplicado! Constelação aumentada para C"
                + personagem.getNivelConstelacao() + ".";
    }
}
