package com.gacha.model;

import com.gacha.enums.Raridade;
import com.gacha.interfaces.Invocavel;

import java.util.UUID;

/**
 * Classe abstrata base de todos os personagens.
 * Demonstra HERANÇA (classes filhas Guerreiro, Mago e Arqueiro),
 * ENCAPSULAMENTO (todos os atributos privados com getters/setters)
 * e implementação de INTERFACE (Invocavel).
 */
public abstract class Personagem implements Invocavel {

    private String id;
    private String nome;
    private Raridade raridade;
    private int nivelConstelacao;
    private String classe;

    protected Personagem(String nome, Raridade raridade, String classe) {
        this.id = UUID.randomUUID().toString();
        this.nome = nome;
        this.raridade = raridade;
        this.classe = classe;
        this.nivelConstelacao = 1;
    }

    /**
     * Método abstrato sobrescrito por cada classe filha.
     * Base da demonstração de POLIMORFISMO (despacho dinâmico).
     */
    public abstract void exibirInfo();

    public String obterDescricao() {
        return String.format("%s [%s] - Raridade: %s - C%d",
                nome, classe, raridade.getDescricao(), nivelConstelacao);
    }

    @Override
    public void invocar() {
        System.out.println("✨ Invocando " + nome + " (" + raridade.getDescricao() + ")...");
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Raridade getRaridade() {
        return raridade;
    }

    public void setRaridade(Raridade raridade) {
        this.raridade = raridade;
    }

    public int getNivelConstelacao() {
        return nivelConstelacao;
    }

    public void setNivelConstelacao(int nivelConstelacao) {
        this.nivelConstelacao = nivelConstelacao;
    }

    public String getClasse() {
        return classe;
    }

    public void setClasse(String classe) {
        this.classe = classe;
    }
}
