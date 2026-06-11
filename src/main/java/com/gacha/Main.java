package com.gacha;

import com.gacha.controller.GachaController;
import com.gacha.model.Jogador;
import com.gacha.model.RegistroHistorico;
import com.gacha.repository.Inventario;
import com.gacha.repository.RepositorioDados;
import com.gacha.service.SistemaCaixas;

import java.util.ArrayList;
import java.util.List;

/**
 * Ponto de entrada: carrega os dados salvos e inicia o servidor HTTP na porta 8080.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        RepositorioDados repositorio = new RepositorioDados("dados-jogador.txt");
        Jogador jogador = new Jogador();
        Inventario inventario = new Inventario();
        List<RegistroHistorico> historico = new ArrayList<>();
        repositorio.carregar(jogador, inventario, historico);

        SistemaCaixas sistemaCaixas = new SistemaCaixas(jogador, inventario, historico, repositorio);
        GachaController controller = new GachaController(sistemaCaixas);
        controller.iniciar(8080);

        System.out.println("==================================================");
        System.out.println("  ⚔️  Sistema Gacha RPG - Loot Boxes iniciado!");
        System.out.println("  Servidor: http://localhost:8080");
        System.out.println("  Saldo atual: " + jogador.getGemas() + " gemas | "
                + jogador.getMoedas() + " moedas");
        System.out.println("  Endpoints:");
        System.out.println("    GET  /jogador");
        System.out.println("    POST /diaria/resgatar");
        System.out.println("    GET  /caixas");
        System.out.println("    POST /caixas/abrir/{id}");
        System.out.println("    GET  /inventario");
        System.out.println("    GET  /inventario/{nome}");
        System.out.println("    POST /inventario/vender/{nome}");
        System.out.println("    GET  /historico");
        System.out.println("  Abra frontend/index.html no navegador.");
        System.out.println("==================================================");
    }
}
