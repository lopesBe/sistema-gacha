# ⚔️ Sistema Gacha RPG — Economia de Caixas (Loot Boxes)

Projeto acadêmico que simula uma economia completa de **loot boxes**, inspirada em CS:GO/CS2, Genshin Impact e Solo Leveling. O jogador gasta **gemas** para abrir caixas, recebe moedas, skins e personagens de 6 raridades, gerencia o inventário, vende duplicatas e resgata recompensas diárias — com **persistência total dos dados**.

## Tecnologias

- **Backend:** Java 17, Maven, POO pura, servidor HTTP do JDK (sem frameworks, sem banco de dados)
- **Frontend:** HTML, CSS e JavaScript puro (Fetch API)
- **Persistência:** arquivo texto (`dados-jogador.txt`) salvo a cada alteração

## Economia

### Gemas e progressão

- Novo jogador recebe **45 gemas iniciais**.
- **Recompensa diária:** +45 gemas a cada 24 horas, com contador regressivo e bloqueio de resgate duplo.
- Itens podem ser **vendidos** por gemas, dando utilidade às duplicatas.
- **Câmbio:** moedas podem ser trocadas por gemas na taxa de **5 🪙 = 1 💎**, em múltiplos de 5 (`POST /cambio/trocar/{moedas}`). A taxa fica em `Jogador.TAXA_CAMBIO` e pode ser ajustada sem alterar a lógica.
- A economia incentiva juntar gemas para caixas superiores, que têm retorno esperado melhor.

### Caixas e custos

| Caixa | Custo | Perfil |
|-------|-------|--------|
| 📦 Caixa Comum | 15 gemas | Principal para iniciantes: muitas moedas, chance pequena de itens |
| 📦 Caixa Premium | 50 gemas | Menos moedas, mais skins comuns/raras, chance moderada de épicos |
| 📦 Caixa Épica | 100 gemas | Alta chance de raros, boa chance de épicos, lendários relevantes |
| 📦 Caixa Lendária | 250 gemas | Foco em épicos/lendários e chance de itens exclusivos |

As probabilidades completas de cada caixa são exibidas ao usuário no frontend (e via `GET /caixas`). Os pesos das tabelas de loot ficam centralizados em `SistemaCaixas` e podem ser ajustados sem alterar a lógica.

### Raridades e valores de venda

| Raridade | Cor | Venda (gemas) |
|----------|-----|---------------|
| Comum | Cinza | 8 |
| Incomum | Verde | 18 |
| Raro | Azul | 30 |
| Épico | Roxo | 60 |
| Lendário | Dourado | 120 |
| Exclusivo | Vermelho | 250 |

Os valores ficam no enum `Raridade` e podem ser ajustados sem tocar na lógica principal.

### Duplicatas

Quando o jogador ganha um item já existente, **nenhum objeto novo é mantido**: a quantidade do item é acumulada (ex.: `Skin Ouro x3`). A venda remove uma unidade por vez.

## Como Executar

```bash
mvn compile
mvn exec:java                                          # servidor em http://localhost:8080
mvn exec:java "-Dexec.mainClass=com.gacha.MainTest"    # roteiro de testes no console
```

Com o servidor rodando, abra `frontend/index.html` no navegador.

## Endpoints

| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/jogador` | Saldo de gemas/moedas e estado da recompensa diária |
| POST | `/diaria/resgatar` | Resgata +45 gemas (1x a cada 24h) |
| GET | `/caixas` | Caixas, custos, recompensas e probabilidades |
| POST | `/caixas/abrir/{id}` | Abre uma caixa (COMUM, PREMIUM, EPICA, LENDARIA) |
| GET | `/inventario` | Lista o inventário com quantidades e valores de venda |
| GET | `/inventario/{nome}` | Busca um item pelo nome (404 se não existir) |
| POST | `/inventario/vender/{nome}` | Vende 1 unidade do item e credita gemas |
| POST | `/cambio/trocar/{moedas}` | Troca moedas por gemas (5 moedas = 1 gema, múltiplos de 5) |
| GET | `/historico` | Últimas recompensas (item, raridade, caixa, data) |

## Estrutura do Projeto

```
src/main/java/com/gacha/
├── controller/   GachaController (endpoints HTTP + CORS)
├── service/      SistemaCaixas (tabelas de loot, diária, venda)
├── factory/      PersonagemFactory + fábricas concretas (Factory Method)
├── model/        Item, Personagem, Guerreiro, Mago, Arqueiro, Skin,
│                 Jogador, Recompensa, RegistroHistorico
├── repository/   Inventario (Map) e RepositorioDados (persistência)
├── exception/    InventarioException, PersonagemDuplicadoException,
│                 InvocacaoInvalidaException, GemasInsuficientesException,
│                 RecompensaDiariaException
├── interfaces/   Invocavel
├── enums/        Raridade, TipoCaixa
├── Main.java     Carrega os dados salvos e inicia o servidor
└── MainTest.java Roteiro de 8 testes
frontend/
├── index.html    Caixas, inventário com filtros/busca, histórico, diária
├── style.css     Tema RPG, animações de abertura e efeitos por raridade
└── script.js     Fetch API, contador regressivo, venda com confirmação
```

## Diagrama UML (Mermaid)

```mermaid
classDiagram
    direction TB

    class Invocavel {
        <<interface>>
        +invocar() void
    }

    class Raridade {
        <<enumeration>>
        COMUM
        INCOMUM
        RARO
        EPICO
        LENDARIO
        EXCLUSIVO
        -descricao : String
        -cor : String
        -valorVenda : int
        +getDescricao() String
        +getCor() String
        +getValorVenda() int
    }

    class TipoCaixa {
        <<enumeration>>
        COMUM
        PREMIUM
        EPICA
        LENDARIA
        -nome : String
        -custo : int
        +getNome() String
        +getCusto() int
    }

    class Item {
        <<abstract>>
        -id : String
        -nome : String
        -raridade : Raridade
        -quantidade : int
        -tipo : String
        #Item(nome, raridade, tipo)
        +exibirInfo()* void
        +obterDescricao() String
        +getValorVenda() int
    }

    class Personagem {
        <<abstract>>
        -classe : String
        #Personagem(nome, raridade, classe)
        +invocar() void
    }

    class Guerreiro {
        +exibirInfo() void
    }
    class Mago {
        +exibirInfo() void
    }
    class Arqueiro {
        +exibirInfo() void
    }
    class Skin {
        +exibirInfo() void
    }

    class PersonagemFactory {
        <<abstract>>
        -nome : String
        -raridade : Raridade
        #getNome() String
        #getRaridade() Raridade
        +criarPersonagem()* Personagem
    }
    class GuerreiroFactory {
        +criarPersonagem() Personagem
    }
    class MagoFactory {
        +criarPersonagem() Personagem
    }
    class ArqueiroFactory {
        +criarPersonagem() Personagem
    }

    class Jogador {
        -gemas : int
        -moedas : int
        -ultimoResgateDiario : long
        +gastarGemas(int) void
        +adicionarGemas(int) void
        +adicionarMoedas(int) void
    }

    class Inventario {
        -itens : Map~String, Item~
        +adicionarItemNovo(Item) void
        +incrementarQuantidade(String) Item
        +removerUmaUnidade(String) void
        +buscarItem(String) Item
        +listarItens() List~Item~
        +quantidadeItens() int
    }

    class RepositorioDados {
        -arquivo : Path
        +salvar(Jogador, Inventario, List) void
        +carregar(Jogador, Inventario, List) void
    }

    class SistemaCaixas {
        -jogador : Jogador
        -inventario : Inventario
        -historico : List~RegistroHistorico~
        -tabelasDeLoot : Map~TipoCaixa, List~EntradaLoot~~
        +abrirCaixa(TipoCaixa) Recompensa
        +resgatarRecompensaDiaria() int
        +venderItem(String) int
        +tempoRestanteDiariaMs() long
    }

    class GachaController {
        -sistemaCaixas : SistemaCaixas
        +iniciar(int) void
        -tratarCaixas(HttpExchange) void
        -tratarInventario(HttpExchange) void
    }

    class Recompensa
    class RegistroHistorico
    class InventarioException
    class PersonagemDuplicadoException
    class GemasInsuficientesException
    class RecompensaDiariaException

    Invocavel <|.. Personagem : implementa
    Item <|-- Personagem : herança
    Item <|-- Skin : herança
    Personagem <|-- Guerreiro : herança
    Personagem <|-- Mago : herança
    Personagem <|-- Arqueiro : herança
    Item --> Raridade : usa

    PersonagemFactory <|-- GuerreiroFactory : herança
    PersonagemFactory <|-- MagoFactory : herança
    PersonagemFactory <|-- ArqueiroFactory : herança
    PersonagemFactory ..> Personagem : cria (Factory Method)

    Inventario o-- Item : agregação
    SistemaCaixas o-- Inventario : agregação
    SistemaCaixas o-- Jogador : agregação
    SistemaCaixas *-- PersonagemFactory : composição
    SistemaCaixas *-- RegistroHistorico : composição
    SistemaCaixas ..> Recompensa : produz
    SistemaCaixas ..> RepositorioDados : persiste
    SistemaCaixas --> TipoCaixa : usa
    GachaController *-- SistemaCaixas : composição

    InventarioException <|-- PersonagemDuplicadoException : herança
    Inventario ..> InventarioException : lança
    Jogador ..> GemasInsuficientesException : lança
    SistemaCaixas ..> RecompensaDiariaException : lança
```

## Decisões de Design

### 1. Por que `Item`/`Personagem` são classes abstratas e não interfaces?

Elas carregam **estado** (nome, raridade, quantidade) e **comportamento concreto compartilhado** (`obterDescricao()`, `getValorVenda()`). Interfaces não armazenam estado de instância. A interface `Invocavel` é usada onde cabe: define apenas o contrato de capacidade (ser invocável), sem estado.

### 2. Como funciona o Factory Method?

`PersonagemFactory` declara `criarPersonagem()`; cada fábrica concreta decide qual subclasse instanciar. As tabelas de loot guardam fábricas (não objetos), e o `SistemaCaixas` chama `criarPersonagem()` sem conhecer a classe concreta. O `RepositorioDados` também reutiliza as fábricas ao restaurar os dados salvos. Novas classes de personagem entram sem alterar o serviço (Open/Closed).

### 3. Como funciona o Polimorfismo?

O inventário trabalha com `List<Item>`/`Map<String, Item>`. Chamadas como `item.exibirInfo()` sofrem **despacho dinâmico**: Guerreiro, Mago, Arqueiro e Skin executam versões diferentes. O Teste 7 do `MainTest` demonstra isso no console.

### 4. Como o Inventário evita duplicações?

`Map<String, Item>` com o **nome como chave** garante unicidade por construção. Ao receber um item repetido, `adicionarItemNovo()` lança `PersonagemDuplicadoException` e o `SistemaCaixas` chama `incrementarQuantidade()`, que **reaproveita o mesmo objeto** e apenas acumula a quantidade (x2, x3...).

### 5. Como as exceções protegem as regras de negócio?

- `GemasInsuficientesException` impede abrir caixas sem saldo: o desconto só ocorre se houver gemas.
- `RecompensaDiariaException` bloqueia resgate antes de 24h e informa o tempo restante.
- `PersonagemDuplicadoException` dispara o fluxo de acumulação de duplicatas.
- `InventarioException` impede buscas/vendas de itens inexistentes (HTTP 404).
- `InvocacaoInvalidaException` bloqueia aberturas com parâmetros inválidos (HTTP 400).

O tratamento com `try/catch/finally` aparece no `SistemaCaixas`, no `GachaController` e em todos os testes do `MainTest`.

### 6. Como funciona a persistência?

A cada alteração (abertura, venda, diária), o `RepositorioDados` grava gemas, moedas, inventário com quantidades, histórico e último resgate no arquivo `dados-jogador.txt`. Ao iniciar, o `Main` recarrega tudo: os dados sobrevivem a atualizações de página, fechamento do navegador e reinício da aplicação.

## Roteiro de Testes (`MainTest`)

1. Abertura de Caixa Comum com gemas suficientes
2. Bloqueio por gemas insuficientes (Caixa Lendária)
3. Duplicata acumulando quantidade no mesmo objeto
4. Venda de item creditando gemas
5. Recompensa diária (resgate + bloqueio de resgate duplo)
6. Inventário vazio e busca inválida (exceção)
7. Polimorfismo com `List<Item>`
8. Factory Method com as três fábricas concretas
