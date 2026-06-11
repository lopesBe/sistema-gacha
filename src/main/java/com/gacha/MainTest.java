package com.gacha;

import com.gacha.enums.Raridade;
import com.gacha.enums.TipoCaixa;
import com.gacha.exception.GemasInsuficientesException;
import com.gacha.exception.InventarioException;
import com.gacha.exception.InvocacaoInvalidaException;
import com.gacha.exception.PersonagemDuplicadoException;
import com.gacha.exception.RecompensaDiariaException;
import com.gacha.factory.ArqueiroFactory;
import com.gacha.factory.GuerreiroFactory;
import com.gacha.factory.MagoFactory;
import com.gacha.factory.PersonagemFactory;
import com.gacha.model.Arqueiro;
import com.gacha.model.Guerreiro;
import com.gacha.model.Item;
import com.gacha.model.Jogador;
import com.gacha.model.Mago;
import com.gacha.model.Personagem;
import com.gacha.model.Recompensa;
import com.gacha.model.Skin;
import com.gacha.repository.Inventario;
import com.gacha.service.SistemaCaixas;

import java.util.ArrayList;
import java.util.List;

/**
 * Roteiro de testes da economia de caixas. Resultados exibidos no console.
 * Os testes usam SistemaCaixas sem persistência para não afetar o jogo salvo.
 */
public class MainTest {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("     ROTEIRO DE TESTES - SISTEMA GACHA (CAIXAS)");
        System.out.println("==================================================\n");

        teste1AberturaCaixaComum();
        teste2GemasInsuficientes();
        teste3DuplicataAcumulaQuantidade();
        teste4VendaDeItem();
        teste5RecompensaDiaria();
        teste6InventarioVazioEBuscaInvalida();
        teste7Polimorfismo();
        teste8FactoryMethod();

        System.out.println("==================================================");
        System.out.println("        TODOS OS TESTES FORAM EXECUTADOS");
        System.out.println("==================================================");
    }

    private static SistemaCaixas novoSistema(Jogador jogador, Inventario inventario) {
        return new SistemaCaixas(jogador, inventario, new ArrayList<>(), null);
    }

    private static void teste1AberturaCaixaComum() {
        System.out.println("--- Teste 1: Abertura de Caixa Comum (15 gemas) ---");
        Jogador jogador = new Jogador(); // começa com 45 gemas
        SistemaCaixas sistema = novoSistema(jogador, new Inventario());
        try {
            Recompensa recompensa = sistema.abrirCaixa(TipoCaixa.COMUM);
            System.out.println("Recompensa: " + recompensa.getDescricao()
                    + " [" + recompensa.getRaridade().getDescricao() + "]");
            System.out.println("Gemas restantes: " + jogador.getGemas() + " (esperado: 30)");
        } catch (GemasInsuficientesException | InvocacaoInvalidaException e) {
            System.out.println("Falha na abertura: " + e.getMessage());
        } finally {
            System.out.println("Teste 1 finalizado.\n");
        }
    }

    private static void teste2GemasInsuficientes() {
        System.out.println("--- Teste 2: Gemas insuficientes para Caixa Lendária (250 gemas) ---");
        Jogador jogador = new Jogador(); // 45 gemas
        SistemaCaixas sistema = novoSistema(jogador, new Inventario());
        try {
            sistema.abrirCaixa(TipoCaixa.LENDARIA);
            System.out.println("ERRO: a exceção esperada não foi lançada!");
        } catch (GemasInsuficientesException e) {
            System.out.println("Bloqueio correto: " + e.getMessage());
            System.out.println("Saldo intacto: " + jogador.getGemas() + " gemas");
        } catch (InvocacaoInvalidaException e) {
            System.out.println("Falha inesperada: " + e.getMessage());
        } finally {
            System.out.println("Teste 2 finalizado.\n");
        }
    }

    private static void teste3DuplicataAcumulaQuantidade() {
        System.out.println("--- Teste 3: Duplicata acumulando quantidade ---");
        Inventario inventario = new Inventario();
        Skin skin = new Skin("Skin Ouro", Raridade.LENDARIO);
        try {
            inventario.adicionarItemNovo(skin);
            System.out.println("Primeira obtenção: " + skin.obterDescricao());
            try {
                inventario.adicionarItemNovo(new Skin("Skin Ouro", Raridade.LENDARIO));
            } catch (PersonagemDuplicadoException e) {
                System.out.println("Duplicata detectada: " + e.getMessage());
                Item atualizado = inventario.incrementarQuantidade("Skin Ouro");
                System.out.println("Resultado: " + atualizado.obterDescricao());
                System.out.println("Mesmo objeto reaproveitado? " + (atualizado == skin));
            }
        } catch (InventarioException e) {
            System.out.println("Erro no inventário: " + e.getMessage());
        } finally {
            System.out.println("Itens distintos no inventário: " + inventario.quantidadeItens());
            System.out.println("Teste 3 finalizado.\n");
        }
    }

    private static void teste4VendaDeItem() {
        System.out.println("--- Teste 4: Venda de item ---");
        Jogador jogador = new Jogador();
        Inventario inventario = new Inventario();
        try {
            inventario.adicionarItemNovo(new Skin("Skin Dragão", Raridade.EPICO));
            SistemaCaixas sistema = novoSistema(jogador, inventario);
            System.out.println("Gemas antes da venda: " + jogador.getGemas());
            int valor = sistema.venderItem("Skin Dragão");
            System.out.println("Item vendido por " + valor + " gemas (raridade Épico).");
            System.out.println("Gemas após a venda: " + jogador.getGemas());
            System.out.println("Itens no inventário: " + inventario.quantidadeItens());
        } catch (InventarioException e) {
            System.out.println("Erro na venda: " + e.getMessage());
        } finally {
            System.out.println("Teste 4 finalizado.\n");
        }
    }

    private static void teste5RecompensaDiaria() {
        System.out.println("--- Teste 5: Recompensa diária ---");
        Jogador jogador = new Jogador();
        SistemaCaixas sistema = novoSistema(jogador, new Inventario());
        try {
            int gemas = sistema.resgatarRecompensaDiaria();
            System.out.println("Resgate efetuado: +" + gemas + " gemas. Saldo: " + jogador.getGemas());
            sistema.resgatarRecompensaDiaria();
            System.out.println("ERRO: o segundo resgate deveria ter sido bloqueado!");
        } catch (RecompensaDiariaException e) {
            System.out.println("Segundo resgate bloqueado: " + e.getMessage());
            System.out.println("Tempo restante (ms): " + e.getTempoRestanteMs());
        } finally {
            System.out.println("Teste 5 finalizado.\n");
        }
    }

    private static void teste6InventarioVazioEBuscaInvalida() {
        System.out.println("--- Teste 6: Inventário vazio e busca inválida ---");
        Inventario inventario = new Inventario();
        try {
            System.out.println("Quantidade de itens: " + inventario.quantidadeItens());
            System.out.println("Lista vazia? " + inventario.listarItens().isEmpty());
            inventario.buscarItem("Naruto");
            System.out.println("ERRO: a exceção esperada não foi lançada!");
        } catch (InventarioException e) {
            System.out.println("Exceção capturada corretamente: " + e.getMessage());
        } finally {
            System.out.println("Teste 6 finalizado.\n");
        }
    }

    private static void teste7Polimorfismo() {
        System.out.println("--- Teste 7: Polimorfismo (despacho dinâmico) ---");
        List<Item> itens = List.of(
                new Guerreiro("Sung Jin-Woo", Raridade.LENDARIO),
                new Mago("Feiticeira", Raridade.RARO),
                new Arqueiro("Gilgamesh", Raridade.LENDARIO),
                new Skin("Skin Monarca", Raridade.EXCLUSIVO));
        try {
            for (Item item : itens) {
                // A mesma chamada executa implementações diferentes
                item.exibirInfo();
            }
        } finally {
            System.out.println("Teste 7 finalizado.\n");
        }
    }

    private static void teste8FactoryMethod() {
        System.out.println("--- Teste 8: Factory Method ---");
        List<PersonagemFactory> fabricas = List.of(
                new GuerreiroFactory("Paladino", Raridade.EPICO),
                new MagoFactory("Arquimago", Raridade.EPICO),
                new ArqueiroFactory("Caçador Sombrio", Raridade.EPICO));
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
