package com.gacha.service;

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
import com.gacha.model.Item;
import com.gacha.model.Jogador;
import com.gacha.model.Recompensa;
import com.gacha.model.RegistroHistorico;
import com.gacha.model.Skin;
import com.gacha.repository.Inventario;
import com.gacha.repository.RepositorioDados;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

/**
 * Núcleo da economia do jogo: caixas (loot boxes), recompensa diária,
 * venda de itens e controle de duplicatas, com persistência em arquivo.
 */
public class SistemaCaixas {

    public static final long INTERVALO_DIARIA_MS = 24L * 60 * 60 * 1000;
    private static final int LIMITE_HISTORICO = 100;

    private final Jogador jogador;
    private final Inventario inventario;
    private final List<RegistroHistorico> historico;
    private final RepositorioDados repositorio;
    private final Random random;
    private final Map<Raridade, List<PersonagemFactory>> personagensPorRaridade;
    private final Map<Raridade, List<String>> skinsPorRaridade;
    private final Map<TipoCaixa, List<EntradaLoot>> tabelasDeLoot;

    public SistemaCaixas(Jogador jogador, Inventario inventario,
                         List<RegistroHistorico> historico, RepositorioDados repositorio) {
        this.jogador = jogador;
        this.inventario = inventario;
        this.historico = historico;
        this.repositorio = repositorio;
        this.random = new Random();
        this.personagensPorRaridade = criarPersonagens();
        this.skinsPorRaridade = criarSkins();
        this.tabelasDeLoot = criarTabelasDeLoot();
    }

    private Map<Raridade, List<PersonagemFactory>> criarPersonagens() {
        Map<Raridade, List<PersonagemFactory>> mapa = new EnumMap<>(Raridade.class);
        mapa.put(Raridade.COMUM, List.of(
                new GuerreiroFactory("Goblin", Raridade.COMUM),
                new GuerreiroFactory("Soldado", Raridade.COMUM),
                new MagoFactory("Aprendiz", Raridade.COMUM)));
        mapa.put(Raridade.RARO, List.of(
                new GuerreiroFactory("Cavaleiro", Raridade.RARO),
                new MagoFactory("Feiticeira", Raridade.RARO),
                new ArqueiroFactory("Assassino", Raridade.RARO)));
        mapa.put(Raridade.EPICO, List.of(
                new GuerreiroFactory("Paladino", Raridade.EPICO),
                new MagoFactory("Arquimago", Raridade.EPICO),
                new ArqueiroFactory("Caçador Sombrio", Raridade.EPICO)));
        mapa.put(Raridade.LENDARIO, List.of(
                new GuerreiroFactory("Sung Jin-Woo", Raridade.LENDARIO),
                new ArqueiroFactory("Gilgamesh", Raridade.LENDARIO),
                new GuerreiroFactory("Goku", Raridade.LENDARIO)));
        mapa.put(Raridade.EXCLUSIVO, List.of(
                new GuerreiroFactory("Monarca das Sombras", Raridade.EXCLUSIVO)));
        return mapa;
    }

    private Map<Raridade, List<String>> criarSkins() {
        Map<Raridade, List<String>> mapa = new EnumMap<>(Raridade.class);
        mapa.put(Raridade.COMUM, List.of("Skin Militar", "Skin Urbana"));
        mapa.put(Raridade.RARO, List.of("Skin Ártica", "Skin Caçador"));
        mapa.put(Raridade.EPICO, List.of("Skin Dragão", "Skin Fantasma"));
        mapa.put(Raridade.LENDARIO, List.of("Skin Ouro", "Skin Celestial"));
        mapa.put(Raridade.EXCLUSIVO, List.of("Skin Monarca"));
        return mapa;
    }

    /**
     * Tabelas de loot balanceadas. Pesos em "por mil": a soma de cada tabela
     * é 1000 (100%). Quanto mais cara a caixa, melhor o retorno esperado.
     */
    private Map<TipoCaixa, List<EntradaLoot>> criarTabelasDeLoot() {
        Map<TipoCaixa, List<EntradaLoot>> mapa = new EnumMap<>(TipoCaixa.class);
        mapa.put(TipoCaixa.COMUM, List.of(
                EntradaLoot.moedas(200, 15, Raridade.COMUM),
                EntradaLoot.moedas(180, 20, Raridade.COMUM),
                EntradaLoot.moedas(170, 25, Raridade.COMUM),
                EntradaLoot.moedas(120, 40, Raridade.INCOMUM),
                EntradaLoot.moedas(80, 50, Raridade.INCOMUM),
                entradaSkin(80, Raridade.COMUM),
                entradaPersonagem(80, Raridade.COMUM),
                entradaSkin(35, Raridade.RARO),
                entradaPersonagem(35, Raridade.RARO),
                entradaSkin(10, Raridade.LENDARIO),
                entradaPersonagem(10, Raridade.LENDARIO)));
        mapa.put(TipoCaixa.PREMIUM, List.of(
                EntradaLoot.moedas(150, 60, Raridade.INCOMUM),
                EntradaLoot.moedas(100, 80, Raridade.INCOMUM),
                entradaSkin(200, Raridade.COMUM),
                entradaPersonagem(100, Raridade.COMUM),
                entradaSkin(150, Raridade.RARO),
                entradaPersonagem(130, Raridade.RARO),
                entradaSkin(60, Raridade.EPICO),
                entradaPersonagem(60, Raridade.EPICO),
                entradaSkin(25, Raridade.LENDARIO),
                entradaPersonagem(25, Raridade.LENDARIO)));
        mapa.put(TipoCaixa.EPICA, List.of(
                EntradaLoot.moedas(100, 120, Raridade.RARO),
                entradaSkin(300, Raridade.RARO),
                entradaPersonagem(120, Raridade.RARO),
                entradaSkin(150, Raridade.EPICO),
                entradaPersonagem(150, Raridade.EPICO),
                entradaSkin(75, Raridade.LENDARIO),
                entradaPersonagem(75, Raridade.LENDARIO),
                entradaSkin(15, Raridade.EXCLUSIVO),
                entradaPersonagem(15, Raridade.EXCLUSIVO)));
        mapa.put(TipoCaixa.LENDARIA, List.of(
                EntradaLoot.moedas(50, 300, Raridade.RARO),
                entradaSkin(75, Raridade.RARO),
                entradaPersonagem(75, Raridade.RARO),
                entradaSkin(225, Raridade.EPICO),
                entradaPersonagem(225, Raridade.EPICO),
                entradaSkin(140, Raridade.LENDARIO),
                entradaPersonagem(140, Raridade.LENDARIO),
                entradaSkin(35, Raridade.EXCLUSIVO),
                entradaPersonagem(35, Raridade.EXCLUSIVO)));
        return mapa;
    }

    private EntradaLoot entradaSkin(int peso, Raridade raridade) {
        return EntradaLoot.item(peso, "Skin " + raridade.getDescricao().toLowerCase(), raridade,
                () -> new Skin(sortearNome(skinsPorRaridade.get(raridade)), raridade));
    }

    private EntradaLoot entradaPersonagem(int peso, Raridade raridade) {
        return EntradaLoot.item(peso, "Personagem " + raridade.getDescricao().toLowerCase(), raridade,
                () -> sortearFabrica(raridade).criarPersonagem());
    }

    /**
     * Abre uma caixa: valida o saldo, desconta as gemas imediatamente,
     * sorteia a recompensa e atualiza inventário, histórico e persistência.
     */
    public Recompensa abrirCaixa(TipoCaixa caixa)
            throws GemasInsuficientesException, InvocacaoInvalidaException {
        if (caixa == null) {
            throw new InvocacaoInvalidaException("Caixa inválida: a abertura não pode ser realizada.");
        }
        jogador.gastarGemas(caixa.getCusto());

        EntradaLoot entrada = sortearEntrada(tabelasDeLoot.get(caixa));
        Recompensa recompensa;
        if (entrada.isMoedas()) {
            jogador.adicionarMoedas(entrada.getMoedas());
            recompensa = Recompensa.deMoedas(entrada.getMoedas(), entrada.getRaridade());
        } else {
            Item item = entrada.criarItem();
            recompensa = guardarItem(item);
        }
        registrarHistorico(caixa, recompensa);
        salvar();
        return recompensa;
    }

    private Recompensa guardarItem(Item item) {
        try {
            inventario.adicionarItemNovo(item);
            return Recompensa.deItem(item, true);
        } catch (PersonagemDuplicadoException e) {
            // Duplicata: reaproveita o objeto existente e acumula a quantidade
            try {
                Item existente = inventario.incrementarQuantidade(item.getNome());
                return Recompensa.deItem(existente, false);
            } catch (InventarioException ex) {
                throw new IllegalStateException("Falha ao acumular duplicata: " + ex.getMessage());
            }
        }
    }

    private void registrarHistorico(TipoCaixa caixa, Recompensa recompensa) {
        historico.add(0, new RegistroHistorico(System.currentTimeMillis(),
                caixa.getNome(), recompensa.getDescricao(), recompensa.getRaridade()));
        while (historico.size() > LIMITE_HISTORICO) {
            historico.remove(historico.size() - 1);
        }
    }

    /** Concede 45 gemas a cada 24 horas. */
    public int resgatarRecompensaDiaria() throws RecompensaDiariaException {
        long restante = tempoRestanteDiariaMs();
        if (restante > 0) {
            throw new RecompensaDiariaException(
                    "A recompensa diária já foi resgatada. Aguarde o contador para resgatar novamente.",
                    restante);
        }
        jogador.adicionarGemas(Jogador.RECOMPENSA_DIARIA);
        jogador.setUltimoResgateDiario(System.currentTimeMillis());
        salvar();
        return Jogador.RECOMPENSA_DIARIA;
    }

    public long tempoRestanteDiariaMs() {
        if (jogador.getUltimoResgateDiario() == 0L) {
            return 0L;
        }
        long decorrido = System.currentTimeMillis() - jogador.getUltimoResgateDiario();
        return Math.max(0L, INTERVALO_DIARIA_MS - decorrido);
    }

    /** Vende UMA unidade do item e credita gemas proporcionais à raridade. */
    public int venderItem(String nome) throws InventarioException {
        Item item = inventario.buscarItem(nome);
        int valor = item.getValorVenda();
        inventario.removerUmaUnidade(nome);
        jogador.adicionarGemas(valor);
        salvar();
        return valor;
    }

    /**
     * Troca moedas por gemas na taxa fixa (5 moedas = 1 gema).
     * Exige múltiplos da taxa e saldo suficiente de moedas.
     */
    public int trocarMoedasPorGemas(int moedas) throws InvocacaoInvalidaException {
        if (moedas < Jogador.TAXA_CAMBIO || moedas % Jogador.TAXA_CAMBIO != 0) {
            throw new InvocacaoInvalidaException(
                    "Quantidade inválida: a troca exige múltiplos de "
                            + Jogador.TAXA_CAMBIO + " moedas.");
        }
        if (moedas > jogador.getMoedas()) {
            throw new InvocacaoInvalidaException(
                    "Moedas insuficientes! Necessário: " + moedas
                            + ", saldo atual: " + jogador.getMoedas() + ".");
        }
        int gemas = moedas / Jogador.TAXA_CAMBIO;
        jogador.setMoedas(jogador.getMoedas() - moedas);
        jogador.adicionarGemas(gemas);
        salvar();
        return gemas;
    }

    private EntradaLoot sortearEntrada(List<EntradaLoot> tabela) {
        int total = tabela.stream().mapToInt(EntradaLoot::getPeso).sum();
        int sorteio = random.nextInt(total);
        int acumulado = 0;
        for (EntradaLoot entrada : tabela) {
            acumulado += entrada.getPeso();
            if (sorteio < acumulado) {
                return entrada;
            }
        }
        return tabela.get(tabela.size() - 1);
    }

    private PersonagemFactory sortearFabrica(Raridade raridade) {
        List<PersonagemFactory> grupo = personagensPorRaridade.get(raridade);
        return grupo.get(random.nextInt(grupo.size()));
    }

    private String sortearNome(List<String> nomes) {
        return nomes.get(random.nextInt(nomes.size()));
    }

    private void salvar() {
        if (repositorio != null) {
            repositorio.salvar(jogador, inventario, historico);
        }
    }

    public Jogador getJogador() {
        return jogador;
    }

    public Inventario getInventario() {
        return inventario;
    }

    public List<RegistroHistorico> getHistorico() {
        return historico;
    }

    public List<EntradaLoot> getTabela(TipoCaixa caixa) {
        return tabelasDeLoot.get(caixa);
    }

    /** Entrada da tabela de loot de uma caixa (peso por mil = chance/10 em %). */
    public static final class EntradaLoot {

        private final int peso;
        private final String descricao;
        private final Raridade raridade;
        private final int moedas;
        private final Supplier<Item> criadorItem;

        private EntradaLoot(int peso, String descricao, Raridade raridade,
                            int moedas, Supplier<Item> criadorItem) {
            this.peso = peso;
            this.descricao = descricao;
            this.raridade = raridade;
            this.moedas = moedas;
            this.criadorItem = criadorItem;
        }

        public static EntradaLoot moedas(int peso, int quantidade, Raridade raridade) {
            return new EntradaLoot(peso, quantidade + " moedas", raridade, quantidade, null);
        }

        public static EntradaLoot item(int peso, String descricao, Raridade raridade,
                                       Supplier<Item> criador) {
            return new EntradaLoot(peso, descricao, raridade, 0, criador);
        }

        public boolean isMoedas() {
            return criadorItem == null;
        }

        public Item criarItem() {
            return criadorItem.get();
        }

        public int getPeso() {
            return peso;
        }

        public String getDescricao() {
            return descricao;
        }

        public Raridade getRaridade() {
            return raridade;
        }

        public int getMoedas() {
            return moedas;
        }
    }
}
