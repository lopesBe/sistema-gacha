package com.gacha.model;

import com.gacha.enums.Raridade;

import java.util.UUID;

/**
 * Classe abstrata base de todos os itens colecionáveis (personagens e skins).
 * Controla quantidade (duplicatas acumuladas) e valor de venda por raridade.
 */
public abstract class Item {

    private String id;
    private String nome;
    private Raridade raridade;
    private int quantidade;
    private String tipo;

    protected Item(String nome, Raridade raridade, String tipo) {
        this.id = UUID.randomUUID().toString();
        this.nome = nome;
        this.raridade = raridade;
        this.tipo = tipo;
        this.quantidade = 1;
    }

    /** Sobrescrito por cada subclasse: base do polimorfismo. */
    public abstract void exibirInfo();

    public String obterDescricao() {
        return String.format("%s [%s] - Raridade: %s - x%d",
                nome, tipo, raridade.getDescricao(), quantidade);
    }

    /** Valor de venda em gemas, proporcional à raridade. */
    public int getValorVenda() {
        return raridade.getValorVenda();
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

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
