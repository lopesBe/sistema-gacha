package com.gacha.service;

import com.gacha.enums.Raridade;
import com.gacha.exception.InventarioException;
import com.gacha.exception.InvocacaoInvalidaException;
import com.gacha.exception.PersonagemDuplicadoException;
import com.gacha.factory.ArqueiroFactory;
import com.gacha.factory.GuerreiroFactory;
import com.gacha.factory.MagoFactory;
import com.gacha.factory.PersonagemFactory;
import com.gacha.model.Personagem;
import com.gacha.model.ResultadoInvocacao;
import com.gacha.repository.Inventario;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Serviço responsável pela lógica do Gacha:
 * sorteia a raridade (70% comum, 25% raro, 5% lendário),
 * seleciona o personagem, cria-o por meio do Factory Method
 * e atualiza o inventário (novo personagem ou constelação).
 */
public class SistemaGacha {

    private final Inventario inventario;
    private final Random random;
    private final Map<Raridade, List<PersonagemFactory>> bancoDePersonagens;

    public SistemaGacha(Inventario inventario) {
        this.inventario = inventario;
        this.random = new Random();
        this.bancoDePersonagens = new EnumMap<>(Raridade.class);

        bancoDePersonagens.put(Raridade.COMUM, List.of(
                new GuerreiroFactory("Goblin", Raridade.COMUM),
                new GuerreiroFactory("Soldado", Raridade.COMUM),
                new MagoFactory("Aprendiz", Raridade.COMUM)));

        bancoDePersonagens.put(Raridade.RARO, List.of(
                new GuerreiroFactory("Cavaleiro", Raridade.RARO),
                new MagoFactory("Feiticeira", Raridade.RARO),
                new ArqueiroFactory("Assassino", Raridade.RARO)));

        bancoDePersonagens.put(Raridade.LENDARIO, List.of(
                new GuerreiroFactory("Sung Jin-Woo", Raridade.LENDARIO),
                new ArqueiroFactory("Gilgamesh", Raridade.LENDARIO),
                new GuerreiroFactory("Goku", Raridade.LENDARIO)));
    }

    /**
     * Realiza uma invocação completa com raridade sorteada.
     */
    public ResultadoInvocacao realizarInvocacao() throws InvocacaoInvalidaException {
        return realizarInvocacao(sortearRaridade());
    }

    /**
     * Realiza uma invocação com raridade definida
     * (também utilizada pelo roteiro de testes).
     */
    public ResultadoInvocacao realizarInvocacao(Raridade raridade) throws InvocacaoInvalidaException {
        if (raridade == null) {
            throw new InvocacaoInvalidaException("Raridade inválida: a invocação não pode ser realizada.");
        }
        PersonagemFactory factory = sortearPersonagem(raridade);
        Personagem personagem = factory.criarPersonagem(); // Factory Method em ação
        personagem.invocar();
        try {
            inventario.adicionarPersonagem(personagem);
            return new ResultadoInvocacao(personagem, true);
        } catch (PersonagemDuplicadoException e) {
            // Regra de negócio: duplicata NÃO cria novo objeto,
            // apenas incrementa a constelação do personagem existente.
            try {
                Personagem existente = inventario.incrementarConstelacao(personagem.getNome());
                return new ResultadoInvocacao(existente, false);
            } catch (InventarioException ex) {
                throw new InvocacaoInvalidaException(
                        "Falha ao processar duplicata: " + ex.getMessage());
            }
        }
    }

    /**
     * Sorteia a raridade: 0-69 = COMUM (70%), 70-94 = RARO (25%), 95-99 = LENDARIO (5%).
     */
    public Raridade sortearRaridade() {
        int sorteio = random.nextInt(100);
        if (sorteio < Raridade.COMUM.getProbabilidade()) {
            return Raridade.COMUM;
        }
        if (sorteio < Raridade.COMUM.getProbabilidade() + Raridade.RARO.getProbabilidade()) {
            return Raridade.RARO;
        }
        return Raridade.LENDARIO;
    }

    /**
     * Sorteia aleatoriamente uma fábrica de personagem dentro da raridade.
     */
    public PersonagemFactory sortearPersonagem(Raridade raridade) {
        List<PersonagemFactory> grupo = bancoDePersonagens.get(raridade);
        return grupo.get(random.nextInt(grupo.size()));
    }
}
