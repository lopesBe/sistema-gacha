package com.gacha.repository;

import com.gacha.enums.Raridade;
import com.gacha.factory.ArqueiroFactory;
import com.gacha.factory.GuerreiroFactory;
import com.gacha.factory.MagoFactory;
import com.gacha.model.Item;
import com.gacha.model.Jogador;
import com.gacha.model.Personagem;
import com.gacha.model.RegistroHistorico;
import com.gacha.model.Skin;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Persistência em arquivo texto (sem banco de dados).
 * Garante que gemas, moedas, inventário, duplicatas, histórico e último
 * resgate diário sobrevivam ao reinício da aplicação e do navegador.
 */
public class RepositorioDados {

    private final Path arquivo;

    public RepositorioDados(String caminho) {
        this.arquivo = Path.of(caminho);
    }

    public void salvar(Jogador jogador, Inventario inventario, List<RegistroHistorico> historico) {
        List<String> linhas = new ArrayList<>();
        linhas.add("gemas=" + jogador.getGemas());
        linhas.add("moedas=" + jogador.getMoedas());
        linhas.add("ultimoResgate=" + jogador.getUltimoResgateDiario());
        for (Item item : inventario.listarItens()) {
            String classe = (item instanceof Personagem p) ? p.getClasse() : "-";
            linhas.add("item=" + item.getNome() + ";" + item.getTipo() + ";" + classe + ";"
                    + item.getRaridade().name() + ";" + item.getQuantidade());
        }
        for (RegistroHistorico registro : historico) {
            linhas.add("historico=" + registro.getData() + ";" + registro.getCaixa() + ";"
                    + registro.getDescricao() + ";" + registro.getRaridade().name());
        }
        try {
            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Falha ao salvar os dados: " + e.getMessage());
        }
    }

    public void carregar(Jogador jogador, Inventario inventario, List<RegistroHistorico> historico) {
        if (!Files.exists(arquivo)) {
            return;
        }
        try {
            for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                processarLinha(linha, jogador, inventario, historico);
            }
        } catch (IOException e) {
            System.err.println("Falha ao carregar os dados: " + e.getMessage());
        }
    }

    private void processarLinha(String linha, Jogador jogador, Inventario inventario,
                                List<RegistroHistorico> historico) {
        int separador = linha.indexOf('=');
        if (separador < 0) {
            return;
        }
        String chave = linha.substring(0, separador);
        String valor = linha.substring(separador + 1);
        switch (chave) {
            case "gemas" -> jogador.setGemas(Integer.parseInt(valor));
            case "moedas" -> jogador.setMoedas(Integer.parseInt(valor));
            case "ultimoResgate" -> jogador.setUltimoResgateDiario(Long.parseLong(valor));
            case "item" -> {
                String[] partes = valor.split(";");
                Item item = reconstruirItem(partes[0], partes[1], partes[2], Raridade.valueOf(partes[3]));
                item.setQuantidade(Integer.parseInt(partes[4]));
                inventario.restaurarItem(item);
            }
            case "historico" -> {
                String[] partes = valor.split(";");
                historico.add(new RegistroHistorico(Long.parseLong(partes[0]), partes[1],
                        partes[2], Raridade.valueOf(partes[3])));
            }
            default -> {
                // linha desconhecida: ignorada
            }
        }
    }

    private Item reconstruirItem(String nome, String tipo, String classe, Raridade raridade) {
        if ("Skin".equals(tipo)) {
            return new Skin(nome, raridade);
        }
        // Personagens são recriados por meio do Factory Method
        return switch (classe) {
            case "Mago" -> new MagoFactory(nome, raridade).criarPersonagem();
            case "Arqueiro" -> new ArqueiroFactory(nome, raridade).criarPersonagem();
            default -> new GuerreiroFactory(nome, raridade).criarPersonagem();
        };
    }
}
