package com.gacha.controller;

import com.gacha.enums.Raridade;
import com.gacha.enums.TipoCaixa;
import com.gacha.exception.GemasInsuficientesException;
import com.gacha.exception.InventarioException;
import com.gacha.exception.InvocacaoInvalidaException;
import com.gacha.exception.RecompensaDiariaException;
import com.gacha.model.Item;
import com.gacha.model.Jogador;
import com.gacha.model.Personagem;
import com.gacha.model.Recompensa;
import com.gacha.model.RegistroHistorico;
import com.gacha.service.SistemaCaixas;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Controller HTTP (HttpServer do JDK, sem frameworks).
 * Endpoints:
 *   GET  /jogador                      -> saldo de gemas/moedas e estado da diária
 *   POST /diaria/resgatar              -> resgata a recompensa diária
 *   GET  /caixas                       -> caixas, custos, recompensas e probabilidades
 *   POST /caixas/abrir/{id}            -> abre uma caixa
 *   GET  /inventario                   -> lista o inventário
 *   GET  /inventario/{nome}            -> busca um item pelo nome
 *   POST /inventario/vender/{nome}     -> vende uma unidade do item
 *   GET  /historico                    -> últimas recompensas
 */
public class GachaController {

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());

    private final SistemaCaixas sistemaCaixas;
    private HttpServer servidor;

    public GachaController(SistemaCaixas sistemaCaixas) {
        this.sistemaCaixas = sistemaCaixas;
    }

    public void iniciar(int porta) throws IOException {
        servidor = HttpServer.create(new InetSocketAddress(porta), 0);
        servidor.createContext("/jogador", this::tratarJogador);
        servidor.createContext("/diaria/resgatar", this::tratarDiaria);
        servidor.createContext("/cambio", this::tratarCambio);
        servidor.createContext("/caixas", this::tratarCaixas);
        servidor.createContext("/inventario", this::tratarInventario);
        servidor.createContext("/historico", this::tratarHistorico);
        servidor.setExecutor(Executors.newFixedThreadPool(4));
        servidor.start();
    }

    public void parar() {
        if (servidor != null) {
            servidor.stop(0);
        }
    }

    private void tratarJogador(HttpExchange exchange) throws IOException {
        if (!preparar(exchange, "GET")) {
            return;
        }
        responder(exchange, 200, jogadorJson());
    }

    private void tratarDiaria(HttpExchange exchange) throws IOException {
        if (!preparar(exchange, "POST")) {
            return;
        }
        try {
            int gemas = sistemaCaixas.resgatarRecompensaDiaria();
            responder(exchange, 200, "{\"mensagem\":\"Você recebeu " + gemas
                    + " gemas! Volte em 24 horas.\",\"jogador\":" + jogadorJson() + "}");
        } catch (RecompensaDiariaException e) {
            responder(exchange, 400, "{\"erro\":\"" + e.getMessage()
                    + "\",\"tempoRestanteMs\":" + e.getTempoRestanteMs() + "}");
        }
    }

    private void tratarCambio(HttpExchange exchange) throws IOException {
        aplicarCors(exchange);
        String metodo = exchange.getRequestMethod();
        if ("OPTIONS".equalsIgnoreCase(metodo)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        String caminho = exchange.getRequestURI().getPath();
        if ("POST".equalsIgnoreCase(metodo) && caminho.startsWith("/cambio/trocar/")) {
            String valor = caminho.substring("/cambio/trocar/".length());
            int moedas;
            try {
                moedas = Integer.parseInt(valor);
            } catch (NumberFormatException e) {
                responder(exchange, 400, "{\"erro\":\"Quantidade de moedas inválida: " + valor + "\"}");
                return;
            }
            try {
                int gemas = sistemaCaixas.trocarMoedasPorGemas(moedas);
                responder(exchange, 200, "{\"mensagem\":\"Troca realizada: " + moedas
                        + " moedas por " + gemas + " gemas!\",\"gemasRecebidas\":" + gemas
                        + ",\"jogador\":" + jogadorJson() + "}");
            } catch (InvocacaoInvalidaException e) {
                responder(exchange, 400, "{\"erro\":\"" + e.getMessage() + "\"}");
            }
            return;
        }
        responder(exchange, 405, "{\"erro\":\"Rota ou método não suportado.\"}");
    }

    private void tratarCaixas(HttpExchange exchange) throws IOException {
        aplicarCors(exchange);
        String metodo = exchange.getRequestMethod();
        if ("OPTIONS".equalsIgnoreCase(metodo)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        String caminho = exchange.getRequestURI().getPath();
        if ("GET".equalsIgnoreCase(metodo)
                && ("/caixas".equals(caminho) || "/caixas/".equals(caminho))) {
            responder(exchange, 200, caixasJson());
            return;
        }
        if ("POST".equalsIgnoreCase(metodo) && caminho.startsWith("/caixas/abrir/")) {
            String id = URLDecoder.decode(
                    caminho.substring("/caixas/abrir/".length()), StandardCharsets.UTF_8);
            TipoCaixa caixa;
            try {
                caixa = TipoCaixa.valueOf(id.toUpperCase());
            } catch (IllegalArgumentException e) {
                responder(exchange, 400, "{\"erro\":\"Caixa desconhecida: " + id + "\"}");
                return;
            }
            try {
                Recompensa recompensa = sistemaCaixas.abrirCaixa(caixa);
                responder(exchange, 200, "{\"recompensa\":" + recompensaJson(recompensa)
                        + ",\"jogador\":" + jogadorJson() + "}");
            } catch (GemasInsuficientesException | InvocacaoInvalidaException e) {
                responder(exchange, 400, "{\"erro\":\"" + e.getMessage() + "\"}");
            }
            return;
        }
        responder(exchange, 405, "{\"erro\":\"Rota ou método não suportado.\"}");
    }

    private void tratarInventario(HttpExchange exchange) throws IOException {
        aplicarCors(exchange);
        String metodo = exchange.getRequestMethod();
        if ("OPTIONS".equalsIgnoreCase(metodo)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        String caminho = exchange.getRequestURI().getPath();

        if ("POST".equalsIgnoreCase(metodo) && caminho.startsWith("/inventario/vender/")) {
            String nome = URLDecoder.decode(
                    caminho.substring("/inventario/vender/".length()), StandardCharsets.UTF_8);
            try {
                int valor = sistemaCaixas.venderItem(nome);
                responder(exchange, 200, "{\"mensagem\":\"'" + nome + "' vendido por " + valor
                        + " gemas!\",\"gemasRecebidas\":" + valor
                        + ",\"jogador\":" + jogadorJson() + "}");
            } catch (InventarioException e) {
                responder(exchange, 404, "{\"erro\":\"" + e.getMessage() + "\"}");
            }
            return;
        }
        if ("GET".equalsIgnoreCase(metodo)) {
            if ("/inventario".equals(caminho) || "/inventario/".equals(caminho)) {
                List<Item> itens = sistemaCaixas.getInventario().listarItens();
                responder(exchange, 200, "{\"quantidade\":"
                        + sistemaCaixas.getInventario().quantidadeItens()
                        + ",\"itens\":["
                        + itens.stream().map(this::itemJson).collect(Collectors.joining(","))
                        + "]}");
                return;
            }
            String nome = URLDecoder.decode(
                    caminho.substring("/inventario/".length()), StandardCharsets.UTF_8);
            try {
                responder(exchange, 200, itemJson(sistemaCaixas.getInventario().buscarItem(nome)));
            } catch (InventarioException e) {
                responder(exchange, 404, "{\"erro\":\"" + e.getMessage() + "\"}");
            }
            return;
        }
        responder(exchange, 405, "{\"erro\":\"Rota ou método não suportado.\"}");
    }

    private void tratarHistorico(HttpExchange exchange) throws IOException {
        if (!preparar(exchange, "GET")) {
            return;
        }
        String json = "[" + sistemaCaixas.getHistorico().stream()
                .limit(50)
                .map(this::registroJson)
                .collect(Collectors.joining(",")) + "]";
        responder(exchange, 200, json);
    }

    // ---------- Construção de JSON ----------

    private String jogadorJson() {
        Jogador jogador = sistemaCaixas.getJogador();
        long restante = sistemaCaixas.tempoRestanteDiariaMs();
        return "{\"gemas\":" + jogador.getGemas()
                + ",\"moedas\":" + jogador.getMoedas()
                + ",\"podeResgatar\":" + (restante == 0)
                + ",\"tempoRestanteMs\":" + restante + "}";
    }

    private String itemJson(Item item) {
        String classe = (item instanceof Personagem p) ? p.getClasse() : "-";
        return "{\"id\":\"" + item.getId() + "\""
                + ",\"nome\":\"" + item.getNome() + "\""
                + ",\"tipo\":\"" + item.getTipo() + "\""
                + ",\"classe\":\"" + classe + "\""
                + raridadeJson(item.getRaridade())
                + ",\"quantidade\":" + item.getQuantidade()
                + ",\"valorVenda\":" + item.getValorVenda() + "}";
    }

    private String recompensaJson(Recompensa recompensa) {
        int quantidade = recompensa.getItem() != null ? recompensa.getItem().getQuantidade() : 0;
        return "{\"tipo\":\"" + recompensa.getTipo() + "\""
                + ",\"descricao\":\"" + recompensa.getDescricao() + "\""
                + raridadeJson(recompensa.getRaridade())
                + ",\"quantidadeMoedas\":" + recompensa.getQuantidadeMoedas()
                + ",\"novo\":" + recompensa.isNovo()
                + ",\"quantidade\":" + quantidade + "}";
    }

    private String registroJson(RegistroHistorico registro) {
        return "{\"data\":" + registro.getData()
                + ",\"dataFormatada\":\"" + FORMATO_DATA.format(Instant.ofEpochMilli(registro.getData())) + "\""
                + ",\"caixa\":\"" + registro.getCaixa() + "\""
                + ",\"descricao\":\"" + registro.getDescricao() + "\""
                + raridadeJson(registro.getRaridade()) + "}";
    }

    private String caixasJson() {
        StringBuilder sb = new StringBuilder("[");
        boolean primeira = true;
        for (TipoCaixa caixa : TipoCaixa.values()) {
            if (!primeira) {
                sb.append(",");
            }
            primeira = false;
            sb.append("{\"id\":\"").append(caixa.name()).append("\"")
              .append(",\"nome\":\"").append(caixa.getNome()).append("\"")
              .append(",\"custo\":").append(caixa.getCusto())
              .append(",\"recompensas\":[");
            List<SistemaCaixas.EntradaLoot> tabela = sistemaCaixas.getTabela(caixa);
            for (int i = 0; i < tabela.size(); i++) {
                SistemaCaixas.EntradaLoot entrada = tabela.get(i);
                if (i > 0) {
                    sb.append(",");
                }
                sb.append("{\"descricao\":\"").append(entrada.getDescricao()).append("\"")
                  .append(raridadeJson(entrada.getRaridade()))
                  .append(",\"chance\":")
                  .append(String.format(Locale.US, "%.1f", entrada.getPeso() / 10.0))
                  .append("}");
            }
            sb.append("]}");
        }
        return sb.append("]").toString();
    }

    private String raridadeJson(Raridade raridade) {
        return ",\"raridade\":\"" + raridade.name() + "\""
                + ",\"raridadeDescricao\":\"" + raridade.getDescricao() + "\""
                + ",\"cor\":\"" + raridade.getCor() + "\"";
    }

    // ---------- Infraestrutura HTTP ----------

    private boolean preparar(HttpExchange exchange, String metodoEsperado) throws IOException {
        aplicarCors(exchange);
        String metodo = exchange.getRequestMethod();
        if ("OPTIONS".equalsIgnoreCase(metodo)) {
            exchange.sendResponseHeaders(204, -1);
            return false;
        }
        if (!metodoEsperado.equalsIgnoreCase(metodo)) {
            responder(exchange, 405,
                    "{\"erro\":\"Método não permitido. Utilize " + metodoEsperado + ".\"}");
            return false;
        }
        return true;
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
