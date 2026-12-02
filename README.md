# Farmácia - Design Patterns (Strategy + Builder)

Aplicação Java de console para um sistema simples de farmácia, desenvolvida para o Projeto Final. O projeto modela as entidades **Produto**, **Cliente** e **Venda**, aplicando os padrões de projeto **Strategy** e **Builder**.

## Descrição do Sistema

O sistema permite gerenciar um fluxo simples de vendas de farmácia pelo terminal, mantendo os dados em memória durante a execução:

- **Produto**: representa os itens disponíveis (`id`, `nome`, `preco`).
- **Cliente**: representa os compradores (`id`, `nome`, `cpf`, `idade`).
- **Venda**: relaciona um `Cliente` aos itens comprados (`ItemVenda` com `Produto` e quantidade), usa o padrão **Builder** na montagem e o padrão **Strategy** no cálculo do valor final.

## Tecnologias e Pré-requisitos

- Java 21 (LTS)
- Apache Maven 3.9+ (ou Maven integrado ao IntelliJ IDEA)
- Git

## Estrutura do Projeto

```text
src/main/java/br/com/farmacia/
├── app/
│   └── Main.java
├── model/
│   ├── Produto.java
│   ├── Cliente.java
│   ├── ItemVenda.java
│   ├── Receita.java
│   └── Venda.java
├── strategy/
│   ├── EstrategiaCalculo.java
│   ├── CalculoPadrao.java
│   ├── CalculoComTaxaEntrega.java
│   └── CalculoDescontoIdoso.java
└── builder/
    └── VendaBuilder.java
```

## Instruções de Execução

Clone o repositório:

```bash
git clone [https://github.com/NaiiiLr/farmacia-design-patterns.git](https://github.com/NaiiiLr/farmacia-design-patterns.git)
cd farmacia-design-patterns
```

Execute pelo terminal com Maven:

```bash
mvn compile exec:java
```

Ou abra o projeto no IntelliJ IDEA como projeto Maven e execute a classe `br.com.farmacia.app.Main`.

## Exemplos de Uso

```text
=== Sistema de Farmácia ===
1. Listar produtos
2. Cadastrar produto
3. Listar clientes
4. Cadastrar cliente
5. Registrar venda
6. Listar vendas realizadas
0. Sair
Escolha uma opção: 5
--- Registrar Nova Venda ---

--- Clientes Cadastrados ---
#1 - Ana Paula Souza (CPF: 111.222.333-44)
#2 - Carlos Eduardo Lima (CPF: 555.666.777-88)
#3 - Mariana Rocha (CPF: 999.888.777-66)
Informe o ID do cliente: 1

--- Produtos Disponíveis ---
#1 - Dipirona 500mg (R$ 8,50)
#2 - Paracetamol 750mg (R$ 12,00)
#3 - Vitamina C 1g (R$ 24,90)
#4 - Protetor Solar FPS 50 (R$ 65,00)
Informe o ID do produto: 1
Informe a quantidade: 2
Item adicionado com sucesso!
Deseja adicionar outro produto? (s/n): s

--- Produtos Disponíveis ---
#1 - Dipirona 500mg (R$ 8,50)
#2 - Paracetamol 750mg (R$ 12,00)
#3 - Vitamina C 1g (R$ 24,90)
#4 - Protetor Solar FPS 50 (R$ 65,00)
Informe o ID do produto: 3
Informe a quantidade: 1
Item adicionado com sucesso!
Deseja adicionar outro produto? (s/n): n

Escolha a forma de cálculo:
1. Cálculo Padrão (Balcão)
2. Entrega (taxa padrão de R$ 10,00)
3. Entrega (informar taxa personalizada)
Opção de cálculo: 2
Observação (opcional, pressione Enter para pular): Entregar na portaria

Venda registrada com sucesso!
----------------------------
Cliente: #1 - Ana Paula Souza (CPF: 111.222.333-44)
Itens:
- Dipirona 500mg | Quantidade: 2 | Subtotal: R$ 17,00
- Vitamina C 1g | Quantidade: 1 | Subtotal: R$ 24,90
Subtotal: R$ 41,90
Estratégia: Entrega (taxa de R$ 10,00)
Total: R$ 51,90
Observação: Entregar na portaria
----------------------------
```

## Patterns Utilizados

### Strategy (`br.com.farmacia.strategy`)

- **Problema resolvido:** evita condicionais (`if/else` ou `switch`) dentro de `Venda` para calcular o valor final, permitindo trocar a regra de cálculo sem alterar a classe de venda.
- **Classes envolvidas:**
    - `EstrategiaCalculo`: interface que define `calcularTotal(double subtotal)` e `getDescricao()`.
    - `CalculoPadrao`: venda no balcão, retorna o subtotal sem acréscimo.
    - `CalculoComTaxaEntrega`: soma uma taxa fixa de entrega ao subtotal. A taxa pode ser informada no construtor (não pode ser negativa) ou usar o valor padrão de R$ 10,00.
    - `CalculoDescontoIdoso`: aplica 10% de desconto sobre o subtotal para clientes com 60 anos ou mais (adicionada na extensão, Parte 2).
    - `Venda`: recebe uma `EstrategiaCalculo` e delega o cálculo do total para ela.
- **Como adicionar uma nova regra:** criar uma classe que implemente `EstrategiaCalculo` e passá-la para o `VendaBuilder` com `comEstrategia(...)`. Nenhuma outra classe precisa ser alterada.

```java
EstrategiaCalculo balcao = new CalculoPadrao();
balcao.calcularTotal(50.0);          // 50.0

EstrategiaCalculo entrega = new CalculoComTaxaEntrega();
entrega.calcularTotal(50.0);         // 60.0
entrega.getDescricao();              // "Entrega (taxa de R$ 10,00)"
```

### Builder (`br.com.farmacia.builder`)

- **Problema resolvido:** organiza a construção de uma `Venda` passo a passo, evitando um construtor longo e garantindo que o objeto seja criado somente quando os dados obrigatórios estiverem preenchidos.
- **Classes envolvidas:**
    - `ItemVenda`: relaciona um `Produto` a uma quantidade maior que zero e calcula o subtotal do item.
    - `Venda`: mantém o cliente, uma lista imutável de itens, a estratégia de cálculo e uma observação opcional.
    - `VendaBuilder`: oferece os métodos fluentes `comCliente`, `adicionarItem`, `comEstrategia`, `comObservacao` e `build`.
- **Validações realizadas:**
    - O produto não pode ser nulo.
    - A quantidade deve ser maior que zero.
    - A venda deve possuir um cliente.
    - A venda deve possuir pelo menos um item.
    - A venda deve possuir uma estratégia de cálculo.
- **Imutabilidade:** `Venda` cria uma cópia imutável da lista de itens recebida do Builder.

```java
Venda venda = new VendaBuilder()
        .comCliente(cliente)
        .adicionarItem(produto, 2)
        .comEstrategia(new CalculoPadrao())
        .comObservacao("Retirada no balcão")
        .build();

System.out.println(venda);
```

## Fluxo de Contribuição (Branches e Pull Requests)

A branch `main` é protegida e recebe alterações apenas via **Pull Request**.

### Branches das features (Equipe)

- `feature/strategy` ([Issue #1](https://github.com/NaiiiLr/farmacia-design-patterns/issues/1)): implementação do padrão Strategy (`EstrategiaCalculo`, `CalculoPadrao`, `CalculoComTaxaEntrega`)
- `feature/builder` ([Issue #2](https://github.com/NaiiiLr/farmacia-design-patterns/issues/2)): implementação de `ItemVenda`, `Venda` e `VendaBuilder`
- `feature/cli` ([Issue #3](https://github.com/NaiiiLr/farmacia-design-patterns/issues/3)): implementação do fluxo no console (`Main`)

```bash
git checkout main
git pull origin main
git checkout -b feature/<nome-da-feature>

# Após implementar e atualizar o README:
git add .
git commit -m "feat: descrição da alteração"
git push -u origin feature/<nome-da-feature>
```

Depois do push, abra um **Pull Request** no GitHub para a branch `main` referenciando a issue correspondente (ex.: `Closes #1`).

### Contribuição via Fork

Para equipes que forem estender o projeto ([Issue #4](https://github.com/NaiiiLr/farmacia-design-patterns/issues/4)):

1. Faça um **Fork** deste repositório no GitHub.
2. Clone o seu fork e crie uma branch para a extensão (ex.: `feature/extensao-farmacia`):

```bash
git clone [https://github.com/](https://github.com/)<SEU_USUARIO>/farmacia-design-patterns.git
cd farmacia-design-patterns
git checkout -b feature/extensao-farmacia
```

3. Faça os commits da equipe, envie a branch para o seu fork (`git push -u origin feature/extensao-farmacia`) e abra um **Pull Request** do fork para a branch `main` deste repositório referenciando `Closes #4`.

## Contribuições dos Integrantes

| Integrante     | Usuário GitHub  | Contribuição Principal |
|:---------------|:----------------|:-----------------------|
| **Ian**        | `@NaiiiLr`      | Setup do projeto (`pom.xml`, `.gitignore`, `.editorconfig`), `README.md` base e entidades `Produto` e `Cliente`. |
| **Cristoffer** | `@cristoffer21` | Implementação do padrão Strategy (`EstrategiaCalculo`, `CalculoPadrao`, `CalculoComTaxaEntrega`) e documentação do Strategy. |
| **Ryan**       | `@ryancandeu`   | Implementação do padrão Builder (`ItemVenda`, `Venda`, `VendaBuilder`) e documentação do Builder. |
| **Nathan**     | `@NathanHF`     | Implementação do fluxo no console (`Main`) e exemplos de uso no `README.md`. |

## Declaração de Uso de IA

- **Modelo utilizado:** Gemini 4 Neon.
- **Partes em que foi utilizada:** planejamento da estrutura do projeto, estrutura do `README.md`.


## Extensão do Projeto (Parte 2)

### Base da Venda com Receita (`Builder` — Parte 1)

- **Classe `Receita` (`br.com.farmacia.model.Receita`):** modela a receita médica (`nomeMedico`, `crm` e `data` em `LocalDate`), validando campos obrigatórios, presença de números no CRM e impedindo datas futuras.
- **Campo `exigeReceita` em `Produto`:** indica se o produto requer receita médica (`isExigeReceita()`), preservando o construtor anterior (`false` por padrão) e exibindo `[Exige receita]` na descrição do produto.
- **Cadastro inicial (`Main`):** inclusão de `Amoxicilina 500mg` (`exigeReceita = true`) nos produtos iniciais.

### Desconto para Idosos (`Strategy`)

- **Problema:** a farmácia passou a oferecer 10% de desconto para clientes idosos (60 anos ou mais, conforme o Estatuto da Pessoa Idosa). Sem o Strategy, essa regra viraria mais um `if` dentro de `Venda`.
- **Campo `idade` em `Cliente`:** a idade passa a ser obrigatória (não pode ser negativa) e o método `isIdoso()` indica se o cliente tem direito ao desconto. O limite fica na constante `Cliente.IDADE_MINIMA_IDOSO`. O cadastro de clientes no console agora pede a idade, e os clientes iniciais receberam idades (Carlos Eduardo Lima, 67 anos, é o cliente idoso de exemplo).
- **Nova estratégia `CalculoDescontoIdoso`:** implementa `EstrategiaCalculo` e aplica `PERCENTUAL_DESCONTO` (10%) sobre o subtotal. Ela recebe o `Cliente` no construtor e recusa clientes que não são idosos, então a regra do desconto fica na própria estratégia e não depende só do menu.
- **Menu de cálculo (`Main`):** nova opção `4. Desconto Idoso`. Se o cliente da venda não for idoso, o sistema avisa e pede outra opção.
- **O que não mudou:** `EstrategiaCalculo`, `Venda`, `VendaBuilder`, `CalculoPadrao` e `CalculoComTaxaEntrega` não foram alterados. A nova regra entrou só com uma classe nova, que é o ganho do pattern (aberto para extensão, fechado para modificação).

```java
Cliente carlos = new Cliente(2, "Carlos Eduardo Lima", "555.666.777-88", 67);

EstrategiaCalculo idoso = new CalculoDescontoIdoso(carlos);
idoso.calcularTotal(50.0);           // 45.0
idoso.getDescricao();                // "Desconto Idoso (10% para 60 anos ou mais)"

new CalculoDescontoIdoso(new Cliente(1, "Ana Paula Souza", "111.222.333-44", 34));
// IllegalArgumentException: o desconto é exclusivo para clientes com 60 anos ou mais
```

### Venda com Receita (`Builder` — Parte 2)

- **Problema:** medicamentos controlados, como a Amoxicilina, só podem ser vendidos com receita médica. A venda precisa garantir isso antes de ser criada.
- **Novo passo `comReceita(receita)` no `VendaBuilder`:** adiciona a receita à venda como mais um passo opcional da construção, mantendo a interface fluente.
- **Validação no `build()`:** se algum item exige receita e nenhuma foi informada, o `build()` lança `IllegalStateException`. Assim, nunca existe uma `Venda` de medicamento controlado sem receita.
- **Método `precisaDeReceita()` no `VendaBuilder`:** informa se algum item da venda exige receita. A regra fica no Builder, e o `Main` só pergunta, sem repetir a verificação.
- **`Venda`:** guarda a receita e a mostra no resumo.
- **Menu (`Main`):** ao registrar uma venda, se `builder.precisaDeReceita()` for verdadeiro, o sistema pede médico, CRM e data (`dd/MM/yyyy`). Se a receita for inválida (CRM sem números, data inexistente ou futura), mostra o motivo e pede de novo. O `build()` fica dentro de um `try/catch`: se a venda for recusada, o sistema mostra a mensagem e volta ao menu, sem encerrar o programa.

```java
Venda venda = new VendaBuilder()
        .comCliente(cliente)
        .adicionarItem(amoxicilina, 1)
        .comReceita(new Receita("Dr. João", "CRM/SC 12345", LocalDate.of(2026, 11, 15)))
        .comEstrategia(new CalculoPadrao())
        .build();
```

### Como testar a extensão

Execute `mvn compile exec:java` e escolha a opção `5. Registrar venda`. Os clientes e produtos iniciais já permitem fazer os testes abaixo:

1. **Desconto para idoso:** cliente `2` (Carlos Eduardo Lima, 67 anos), produto `1` (Dipirona 500mg), quantidade `2`, cálculo `4`. Resultado esperado: subtotal R$ 17,00 e **total R$ 15,30**.
2. **Desconto recusado:** cliente `1` (Ana Paula Souza, 34 anos), qualquer produto, cálculo `4`. Resultado esperado: o sistema avisa que o desconto é exclusivo para 60 anos ou mais e pede outra opção.
3. **Venda com receita:** qualquer cliente, produto `5` (Amoxicilina 500mg). Resultado esperado: o sistema pede nome do médico, CRM e data, e a receita aparece no resumo da venda.
4. **Receita inválida:** no teste 3, informe CRM `abc`, data `31/02/2026` ou data futura (ex.: `01/01/2099`). Resultado esperado: o sistema mostra o motivo do erro e pede os dados de novo, sem encerrar o programa.
5. **Cadastro com idade:** opção `4. Cadastrar cliente`, informe uma idade de 60 anos ou mais e depois registre uma venda para esse cliente com o cálculo `4`. Resultado esperado: o desconto de 10% é aplicado.

### Contribuições da Equipe Extensora

| Integrante                 | Usuário GitHub        | Contribuição Principal |
|:---------------------------|:----------------------|:-----------------------|
| **Gabriel Minatto Guedin** | `@minattinho`         | Extensão do padrão Strategy: campo `idade` e método `isIdoso()` em `Cliente`, nova estratégia `CalculoDescontoIdoso` (10% para 60 anos ou mais), opção de desconto no menu de cálculo e idade no cadastro de clientes (`Main`). |
| **Anderson Santos**        | `@andsantosx`         | Criação da classe `Receita` com validações (`model`), adição do campo `exigeReceita` em `Produto` e cadastro inicial da `Amoxicilina 500mg` (`Main`). |
| **Lorenzo Severo Gotuzzo** | `@Lorenbou`           | Armazenamento e exibição da receita em `Venda`, inclusão de `comReceita` no `VendaBuilder` e validação no `build()` quando um produto exige receita médica. |
| **Isabela Madeira José**   | `@isabelamadeirajose` | Fluxo da venda com receita no console: leitura e validação da receita no `Main` (pede os dados de novo se forem inválidos), método `precisaDeReceita()` no `VendaBuilder`, tratamento do erro do `build()` para o programa não encerrar, documentação da venda com receita e seção "Como testar a extensão". |
