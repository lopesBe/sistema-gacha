package com.gacha.controller;

import com.gacha.exception.InventarioException;
import com.gacha.exception.InvocacaoInvalidaException;
import com.gacha.model.Personagem;
import com.gacha.model.ResultadoInvocacao;
import com.gacha.repository.Inventario;
import com.gacha.service.SistemaGacha;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Controller HTTP (sem frameworks, usando o HttpServer do JDK).
 * Endpoints:
 *   POST /gacha/invocar       -> realiza uma invocação
 *   GET  /inventario          -> lista o inventário
 *   GET  /inventario/{nome}   -> busca um personagem pelo nome
 */
public class GachaController {

    private final SistemaGacha sistemaGacha;
    private final Inventario inventario;
    private HttpServer servidor;

    public GachaController(SistemaGacha sistemaGacha, Inventario inventario) {
        this.sistemaGacha = sistemaGacha;
        this.inventario = inventario;
    }

    public void iniciar(int porta) throws IOException {
        servidor = HttpServer.create(new InetSocketAddress(porta), 0);
        servidor.createContext("/gacha/invocar", this::tratarInvocacao);
        servidor.createContext("/inventario", this::tratarInventario);
        servidor.setExecutor(Executors.newFixedThreadPool(4));
        servidor.start();
    }

    public void parar() {
        if (servidor != null) {
            servidor.stop(0);
        }
    }

    private void tratarInvocacao(HttpExchange exchange) throws IOException {
        aplicarCors(exchange);
        String metodo = exchange.getRequestMethod();
        if ("OPTIONS".equalsIgnoreCase(metodo)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        if (!"POST".equalsIgnoreCase(metodo)) {
            responder(exchange, 405, "{\"erro\":\"Método não permitido. Utilize POST.\"}");
            return;
        }
        try {
            ResultadoInvocacao resultado = sistemaGacha.realizarInvocacao();
            String json = "{\"novo\":" + resultado.isNovo()
                    + ",\"mensagem\":\"" + resultado.getMensagem() + "\""
                    + ",\"personagem\":" + paraJson(resultado.getPersonagem()) + "}";
            responder(exchange, 200, json);
        } catch (InvocacaoInvalidaException e) {
            responder(exchange, 400, "{\"erro\":\"" + e.getMessage() + "\"}");
        }
    }

    private void tratarInventario(HttpExchange exchange) throws IOException {
        aplicarCors(exchange);
        String metodo = exchange.getRequestMethod();
        if ("OPTIONS".equalsIgnoreCase(metodo)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        if (!"GET".equalsIgnoreCase(metodo)) {
            responder(exchange, 405, "{\"erro\":\"Método não permitido. Utilize GET.\"}");
            return;
        }
        String caminho = exchange.getRequestURI().getPath();
        if ("/inventario".equals(caminho) || "/inventario/".equals(caminho)) {
            List<Personagem> personagens = inventario.listarPersonagens();
            String json = "{\"quantidade\":" + inventario.quantidadePersonagens()
                    + ",\"personagens\":["
                    + personagens.stream().map(this::paraJson).collect(Collectors.joining(","))
                    + "]}";
            responder(exchange, 200, json);
            return;
        }
        String nome = URLDecoder.decode(
                caminho.substring("/inventario/".length()), StandardCharsets.UTF_8);
        try {
            Personagem personagem = inventario.buscarPersonagem(nome);
            responder(exchange, 200, paraJson(personagem));
        } catch (InventarioException e) {
            responder(exchange, 404, "{\"erro\":\"" + e.getMessage() + "\"}");
        }
    }

    private String paraJson(Personagem p) {
        return "{\"id\":\"" + p.getId() + "\""
                + ",\"nome\":\"" + p.getNome() + "\""
                + ",\"classe\":\"" + p.getClasse() + "\""
                + ",\"raridade\":\"" + p.getRaridade().name() + "\""
                + ",\"raridadeDescricao\":\"" + p.getRaridade().getDescricao() + "\""
                + ",\"nivelConstelacao\":" + p.getNivelConstelacao() + "}";
    }

    private void aplicarCors(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    private void responder(HttpExchange exchange, int status, String corpo) throws IOException {
        byte[] bytes = corpo.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream saida = exchange.getResponseBody()) {
            saida.write(bytes);
        } finally {
            exchange.close();
        }
    }
}
