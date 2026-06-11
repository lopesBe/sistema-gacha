package com.gacha.repository;

import com.gacha.exception.InventarioException;
import com.gacha.exception.PersonagemDuplicadoException;
import com.gacha.model.Personagem;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório em memória dos personagens do jogador.
 * Utiliza Map&lt;String, Personagem&gt; com o NOME como chave,
 * o que impede duplicações indevidas: o mesmo nome nunca
 * gera dois objetos no inventário.
 */
public class Inventario {

    private final Map<String, Personagem> personagens;

    public Inventario() {
        this.personagens = new LinkedHashMap<>();
    }

    /**
     * Adiciona um personagem novo. Se já existir um personagem
     * com o mesmo nome, lança PersonagemDuplicadoException
     * para que o chamador incremente a constelação.
     */
    public void adicionarPersonagem(Personagem personagem) throws PersonagemDuplicadoException {
        if (personagem == null) {
            throw new PersonagemDuplicadoException("Personagem inválido (nulo) não pode ser adicionado.");
        }
        if (personagens.containsKey(personagem.getNome())) {
            throw new PersonagemDuplicadoException(
                    "O personagem '" + personagem.getNome() + "' já existe no inventário.");
        }
        personagens.put(personagem.getNome(), personagem);
    }

    public List<Personagem> listarPersonagens() {
        return new ArrayList<>(personagens.values());
    }

    public Personagem buscarPersonagem(String nome) throws InventarioException {
        Personagem personagem = personagens.get(nome);
        if (personagem == null) {
            throw new InventarioException(
                    "Personagem '" + nome + "' não encontrado no inventário.");
        }
        return personagem;
    }

    public int quantidadePersonagens() {
        return personagens.size();
    }

    /**
     * Incrementa o nível de constelação de um personagem existente.
     * Reaproveita o MESMO objeto, sem criar um novo.
     */
    public Personagem incrementarConstelacao(String nome) throws InventarioException {
        Personagem personagem = buscarPersonagem(nome);
        personagem.setNivelConstelacao(personagem.getNivelConstelacao() + 1);
        return personagem;
    }
}
