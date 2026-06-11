package com.gacha.repository;

import com.gacha.exception.InventarioException;
import com.gacha.exception.PersonagemDuplicadoException;
import com.gacha.model.Item;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório em memória dos itens do jogador (personagens e skins).
 * Usa Map&lt;String, Item&gt; com o NOME como chave: o mesmo nome nunca gera
 * dois objetos. Duplicatas acumulam no atributo quantidade (x2, x3...).
 */
public class Inventario {

    private final Map<String, Item> itens;

    public Inventario() {
        this.itens = new LinkedHashMap<>();
    }

    /**
     * Adiciona um item inédito. Se já existir um item com o mesmo nome,
     * lança PersonagemDuplicadoException para o chamador acumular a duplicata.
     */
    public void adicionarItemNovo(Item item) throws PersonagemDuplicadoException {
        if (item == null) {
            throw new PersonagemDuplicadoException("Item inválido (nulo) não pode ser adicionado.");
        }
        if (itens.containsKey(item.getNome())) {
            throw new PersonagemDuplicadoException(
                    "O item '" + item.getNome() + "' já existe no inventário.");
        }
        itens.put(item.getNome(), item);
    }

    /** Usado pelo repositório de dados ao restaurar o estado salvo em arquivo. */
    public void restaurarItem(Item item) {
        itens.put(item.getNome(), item);
    }

    /**
     * Acumula uma duplicata: reaproveita o MESMO objeto, sem criar um novo,
     * apenas incrementando a quantidade.
     */
    public Item incrementarQuantidade(String nome) throws InventarioException {
        Item item = buscarItem(nome);
        item.setQuantidade(item.getQuantidade() + 1);
        return item;
    }

    /**
     * Remove UMA unidade do item (usado na venda).
     * O item só sai do inventário quando a quantidade chega a zero.
     */
    public void removerUmaUnidade(String nome) throws InventarioException {
        Item item = buscarItem(nome);
        if (item.getQuantidade() <= 1) {
            itens.remove(nome);
        } else {
            item.setQuantidade(item.getQuantidade() - 1);
        }
    }

    public Item buscarItem(String nome) throws InventarioException {
        Item item = itens.get(nome);
        if (item == null) {
            throw new InventarioException("Item '" + nome + "' não encontrado no inventário.");
        }
        return item;
    }

    public List<Item> listarItens() {
        return new ArrayList<>(itens.values());
    }

    public int quantidadeItens() {
        return itens.size();
    }
}
