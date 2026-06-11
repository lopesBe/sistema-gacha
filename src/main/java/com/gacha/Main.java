package com.gacha;

import com.gacha.controller.GachaController;
import com.gacha.repository.Inventario;
import com.gacha.service.SistemaGacha;

/**
 * Ponto de entrada da aplicação: inicia o servidor HTTP na porta 8080.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        Inventario inventario = new Inventario();
        SistemaGacha sistemaGacha = new SistemaGacha(inventario);
        GachaController controller = new GachaController(sistemaGacha, inventario);

        controller.iniciar(8080);

        System.out.println("==================================================");
        System.out.println("  ⚔️  Sistema Gacha RPG iniciado!");
        System.out.println("  Servidor: http://localhost:8080");
        System.out.println("  Endpoints:");
        System.out.println("    POST /gacha/invocar");
        System.out.println("    GET  /inventario");
        System.out.println("    GET  /inventario/{nome}");
        System.out.println("  Abra frontend/index.html no navegador.");
        System.out.println("==================================================");
    }
}
