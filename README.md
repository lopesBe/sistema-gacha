# ⚔️ Sistema Gacha RPG

Projeto acadêmico que simula um sistema **Gacha** semelhante a *Genshin Impact*, *Fate Grand Order* e *Solo Leveling*. O jogador realiza invocações para obter personagens de diferentes raridades, que são armazenados em um inventário em memória.

## Tecnologias

- **Backend:** Java 17, Maven, POO pura (sem banco de dados, dados em memória, servidor HTTP do próprio JDK)
- **Frontend:** HTML, CSS e JavaScript puro (Fetch API)

## Regras de Negócio

| Raridade | Probabilidade | Personagens |
|----------|---------------|-------------|
| Comum | 70% | Goblin, Soldado, Aprendiz |
| Raro | 25% | Cavaleiro, Feiticeira, Assassino |
| Lendário | 5% | Sung Jin-Woo, Gilgamesh, Goku |

- Cada invocação gera um personagem por meio do **Factory Method**.
- Se o personagem **já existe** no inventário, **nenhum objeto novo é mantido**: o atributo `nivelConstelacao` do personagem existente é incrementado (ex.: Goku duplicado vira **Goku C2**).

## Como Executar

### Backend

```bash
mvn compile
mvn exec:java
```

O servidor sobe em `http://localhost:8080`.

### Roteiro de testes (console)

```bash
mvn compile
mvn exec:java -Dexec.mainClass=com.gacha.MainTest
```

### Frontend

Com o backend rodando, abra `frontend/index.html` no navegador.

## Endpoints

| Método | Rota | Descrição |
|--------|------|-----------|
| POST | `/gacha/invocar` | Realiza uma invocação e retorna o personagem sorteado |
| GET | `/inventario` | Lista todo o inventário |
| GET | `/inventario/{nome}` | Busca um personagem pelo nome (404 se não existir) |

## Estrutura do Projeto

```
src/main/java/com/gacha/
├── controller/   GachaController (endpoints HTTP)
├── service/      SistemaGacha (sorteio e regras)
├── factory/      PersonagemFactory + fábricas concretas
├── model/        Personagem, Guerreiro, Mago, Arqueiro, ResultadoInvocacao
├── repository/   Inventario (Map<String, Personagem>)
├── exception/    Exceções customizadas
├── interfaces/   Invocavel
├── enums/        Raridade
├── Main.java     Inicia o servidor
└── MainTest.java Roteiro de 8 testes
frontend/
├── index.html
├── style.css
└── script.js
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
        RARO
        LENDARIO
        -descricao : String
        -probabilidade : int
        +getDescricao() String
        +getProbabilidade() int
    }

    class Personagem {
        <<abstract>>
        -id : String
        -nome : String
        -raridade : Raridade
        -nivelConstelacao : int
        -classe : String
        #Personagem(nome, raridade, classe)
        +exibirInfo()* void
        +obterDescricao() String
        +invocar() void
        +getNome() String
        +setNivelConstelacao(int) void
    }

    class Guerreiro {
        +Guerreiro(nome, raridade)
        +exibirInfo() void
    }
    class Mago {
        +Mago(nome, raridade)
        +exibirInfo() void
    }
    class Arqueiro {
        +Arqueiro(nome, raridade)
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

    class Inventario {
        -personagens : Map~String, Personagem~
        +adicionarPersonagem(Personagem) void
        +listarPersonagens() List~Personagem~
        +buscarPersonagem(String) Personagem
        +quantidadePersonagens() int
        +incrementarConstelacao(String) Personagem
    }

    class SistemaGacha {
        -inventario : Inventario
        -random : Random
        -bancoDePersonagens : Map~Raridade, List~PersonagemFactory~~
        +realizarInvocacao() ResultadoInvocacao
        +sortearRaridade() Raridade
        +sortearPersonagem(Raridade) PersonagemFactory
    }

    class GachaController {
        -sistemaGacha : SistemaGacha
        -inventario : Inventario
        +iniciar(int) void
        -tratarInvocacao(HttpExchange) void
        -tratarInventario(HttpExchange) void
    }

    class InventarioException
    class PersonagemDuplicadoException
    class InvocacaoInvalidaException

    Invocavel <|.. Personagem : implementa
    Personagem <|-- Guerreiro : herança
    Personagem <|-- Mago : herança
    Personagem <|-- Arqueiro : herança
    Personagem --> Raridade : usa

    PersonagemFactory <|-- GuerreiroFactory : herança
    PersonagemFactory <|-- MagoFactory : herança
    PersonagemFactory <|-- ArqueiroFactory : herança
    PersonagemFactory ..> Personagem : cria (Factory Method)

    Inventario o-- Personagem : agregação
    SistemaGacha o-- Inventario : agregação
    SistemaGacha *-- PersonagemFactory : composição
    GachaController *-- SistemaGacha : composição

    InventarioException <|-- PersonagemDuplicadoException : herança
    Inventario ..> InventarioException : lança
    SistemaGacha ..> InvocacaoInvalidaException : lança
```

## Decisões de Design

### 1. Por que `Personagem` é classe abstrata e não interface?

`Personagem` carrega **estado** (id, nome, raridade, nivelConstelacao, classe) e **comportamento concreto compartilhado** (`obterDescricao()`, `invocar()`, getters/setters). Interfaces não armazenam estado de instância. A classe abstrata permite reutilizar atributos e código comum entre Guerreiro, Mago e Arqueiro, enquanto força cada filha a implementar `exibirInfo()`. A interface `Invocavel` é usada onde cabe uma interface: definir apenas um **contrato de capacidade** (ser invocável), sem estado.

### 2. Como funciona o Factory Method?

`PersonagemFactory` declara o método abstrato `criarPersonagem()`. Cada fábrica concreta (`GuerreiroFactory`, `MagoFactory`, `ArqueiroFactory`) decide **qual subclasse concreta** de `Personagem` instanciar. O `SistemaGacha` trabalha apenas com o tipo abstrato `PersonagemFactory`: ele sorteia uma fábrica e chama `criarPersonagem()` sem conhecer a classe concreta criada. Isso desacopla a lógica de sorteio da lógica de criação e permite adicionar novas classes de personagem sem alterar o serviço (princípio **Open/Closed**).

### 3. Como funciona o Polimorfismo?

O sistema percorre uma `List<Personagem>` e chama `personagem.exibirInfo()`. Em tempo de execução, a JVM faz o **despacho dinâmico**: se o objeto é um `Guerreiro`, executa a versão do Guerreiro; se é um `Mago`, a do Mago; e assim por diante. O código cliente é escrito contra a abstração (`Personagem`), mas o comportamento varia conforme o tipo concreto. O Teste 7 do `MainTest` demonstra isso no console.

### 4. Como o Inventário evita duplicações?

O `Inventario` usa `Map<String, Personagem>` com o **nome como chave**, garantindo unicidade por construção. Ao adicionar, se a chave já existe, `adicionarPersonagem()` lança `PersonagemDuplicadoException`. O `SistemaGacha` captura essa exceção e, em vez de manter um novo objeto, chama `incrementarConstelacao()`, que **reaproveita o mesmo objeto** já armazenado e apenas incrementa `nivelConstelacao` (Goku → Goku C2).

### 5. Como as exceções protegem as regras de negócio?

As exceções customizadas tornam as violações de regra **explícitas e impossíveis de ignorar** (checked exceptions):

- `PersonagemDuplicadoException` impede silenciosamente sobrescrever ou duplicar personagens e dispara o fluxo de constelação.
- `InventarioException` impede que buscas inválidas retornem `null` e causem `NullPointerException` adiante; o controller a converte em HTTP 404.
- `InvocacaoInvalidaException` bloqueia invocações com parâmetros inválidos, convertida em HTTP 400.

O tratamento com `try/catch/finally` (visível no `SistemaGacha`, no `GachaController` e no `MainTest`) garante que cada falha tenha resposta controlada e que blocos de finalização sempre executem.
