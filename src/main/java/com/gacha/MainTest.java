package com.gacha;

import com.gacha.enums.Raridade;
import com.gacha.exception.InventarioException;
import com.gacha.exception.InvocacaoInvalidaException;
import com.gacha.exception.PersonagemDuplicadoException;
import com.gacha.factory.ArqueiroFactory;
import com.gacha.factory.GuerreiroFactory;
import com.gacha.factory.MagoFactory;
import com.gacha.factory.PersonagemFactory;
import com.gacha.model.Arqueiro;
import com.gacha.model.Guerreiro;
import com.gacha.model.Mago;
import com.gacha.model.Personagem;
import com.gacha.model.ResultadoInvocacao;
import com.gacha.repository.Inventario;
import com.gacha.service.SistemaGacha;

import java.util.List;

/**
 * Roteiro de testes do Sistema Gacha.
 * Todos os resultados são exibidos no console.
 */
public class MainTest {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("        ROTEIRO DE TESTES - SISTEMA GACHA");
        System.out.println("==================================================\n");

        teste1InvocacaoComum();
        teste2InvocacaoRara();
        teste3InvocacaoLendaria();
        teste4DuplicataAumentaConstelacao();
        teste5InventarioVazio();
        teste6BuscaInvalida();
        teste7Polimorfismo();
        teste8FactoryMethod();

        System.out.println("==================================================");
        System.out.println("        TODOS OS TESTES FORAM EXECUTADOS");
        System.out.println("==================================================");
    }

    private static void teste1InvocacaoComum() {
        System.out.println("--- Teste 1: Invocação comum ---");
        SistemaGacha gacha = new SistemaGacha(new Inventario());
        try {
            ResultadoInvocacao resultado = gacha.realizarInvocacao(Raridade.COMUM);
            System.out.println("Personagem obtido: " + resultado.getPersonagem().obterDescricao());
            System.out.println(resultado.getMensagem());
        } catch (InvocacaoInvalidaException e) {
            System.out.println("Falha na invocação: " + e.getMessage());
        } finally {
            System.out.println("Teste 1 finalizado.\n");
        }
    }

    private static void teste2InvocacaoRara() {
        System.out.println("--- Teste 2: Invocação rara ---");
        SistemaGacha gacha = new SistemaGacha(new Inventario());
        try {
            ResultadoInvocacao resultado = gacha.realizarInvocacao(Raridade.RARO);
            System.out.println("Personagem obtido: " + resultado.getPersonagem().obterDescricao());
            System.out.println(resultado.getMensagem());
        } catch (InvocacaoInvalidaException e) {
            System.out.println("Falha na invocação: " + e.getMessage());
        } finally {
            System.out.println("Teste 2 finalizado.\n");
        }
    }

    private static void teste3InvocacaoLendaria() {
        System.out.println("--- Teste 3: Invocação lendária ---");
        SistemaGacha gacha = new SistemaGacha(new Inventario());
        try {
            ResultadoInvocacao resultado = gacha.realizarInvocacao(Raridade.LENDARIO);
            System.out.println("Personagem obtido: " + resultado.getPersonagem().obterDescricao());
            System.out.println(resultado.getMensagem());
        } catch (InvocacaoInvalidaException e) {
            System.out.println("Falha na invocação: " + e.getMessage());
        } finally {
            System.out.println("Teste 3 finalizado.\n");
        }
    }

    private static void teste4DuplicataAumentaConstelacao() {
        System.out.println("--- Teste 4: Duplicata aumentando constelação ---");
        Inventario inventario = new Inventario();
        PersonagemFactory factory = new GuerreiroFactory("Goku", Raridade.LENDARIO);
        try {
            Personagem goku = factory.criarPersonagem();
            inventario.adicionarPersonagem(goku);
            System.out.println("Primeira invocação: " + goku.obterDescricao());

            Personagem duplicado = factory.criarPersonagem();
            try {
                inventario.adicionarPersonagem(duplicado);
            } catch (PersonagemDuplicadoException e) {
                System.out.println("Duplicata detectada: " + e.getMessage());
                Personagem atualizado = inventario.incrementarConstelacao(duplicado.getNome());
                System.out.println("Resultado: " + atualizado.obterDescricao());
                System.out.println("Nenhum objeto novo foi criado; mesmo objeto? "
                        + (atualizado == goku));
            }
        } catch (InventarioException e) {
            System.out.println("Erro no inventário: " + e.getMessage());
        } finally {
            System.out.println("Quantidade no inventário: " + inventario.quantidadePersonagens());
            System.out.println("Teste 4 finalizado.\n");
        }
    }

    private static void teste5InventarioVazio() {
        System.out.println("--- Teste 5: Inventário vazio ---");
        Inventario inventario = new Inventario();
        try {
            System.out.println("Quantidade de personagens: " + inventario.quantidadePersonagens());
            System.out.println("Lista vazia? " + inventario.listarPersonagens().isEmpty());
        } finally {
            System.out.println("Teste 5 finalizado.\n");
        }
    }

    private static void teste6BuscaInvalida() {
        System.out.println("--- Teste 6: Busca inválida ---");
        Inventario inventario = new Inventario();
        try {
            inventario.buscarPersonagem("Naruto");
            System.out.println("ERRO: a exceção esperada não foi lançada!");
        } catch (InventarioException e) {
            System.out.println("Exceção capturada corretamente: " + e.getMessage());
        } finally {
            System.out.println("Teste 6 finalizado.\n");
        }
    }

    private static void teste7Polimorfismo() {
        System.out.println("--- Teste 7: Polimorfismo (despacho dinâmico) ---");
        List<Personagem> personagens = List.of(
                new Guerreiro("Sung Jin-Woo", Raridade.LENDARIO),
                new Mago("Feiticeira", Raridade.RARO),
                new Arqueiro("Gilgamesh", Raridade.LENDARIO));
        try {
            for (Personagem personagem : personagens) {
                // A mesma chamada executa implementações diferentes
                personagem.exibirInfo();
            }
        } finally {
            System.out.println("Teste 7 finalizado.\n");
        }
    }

    private static void teste8FactoryMethod() {
        System.out.println("--- Teste 8: Factory Method ---");
        List<PersonagemFactory> fabricas = List.of(
                new GuerreiroFactory("Cavaleiro", Raridade.RARO),
                new MagoFactory("Aprendiz", Raridade.COMUM),
                new ArqueiroFactory("Assassino", Raridade.RARO));
        try {
            for (PersonagemFactory fabrica : fabricas) {
                Personagem personagem = fabrica.criarPersonagem();
                System.out.println(fabrica.getClass().getSimpleName() + " criou "
                        + personagem.getClass().getSimpleName() + ": "
                        + personagem.obterDescricao());
            }
        } finally {
            System.out.println("Teste 8 finalizado.\n");
        }
    }
}
