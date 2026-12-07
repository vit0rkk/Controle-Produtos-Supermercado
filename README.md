# Sistema de Controle de Produtos de um Supermercado

Projeto desenvolvido em grupo para a disciplina de **Programação Orientada a Objetos (POO)**, do curso de Sistemas de Informação do IFMA – Campus Monte Castelo.

É uma **aplicação desktop** (janela JavaFX) que permite cadastrar produtos, consultar o estoque e registrar vendas, com baixa automática das quantidades vendidas e registro das movimentações de estoque.

## Funcionalidades

- Cadastro e consulta de produtos.
- Visualização dos produtos em estoque, com indicadores (valor total em estoque, quantidade de produtos, estoque baixo e zerados).
- Pesquisa por nome ou código de barras e ordenação por qualquer coluna da tabela.
- Reposição de estoque de produtos já cadastrados (botão **Repor** na tabela ou página **Repor estoque**).
- Registro de vendas na frente de caixa, com atualização automática do estoque.
- Validação da quantidade disponível antes de concluir uma venda.
- Registro das movimentações de estoque: **ENTRADA** (estoque inicial no cadastro e reposições) e **SAIDA** (vendas).
- Testes automatizados para verificar as principais regras de negócio.

## Tecnologias utilizadas

- **Java 25 (ou superior):** linguagem de programação.
- **JavaFX:** interface gráfica desktop (janelas, tabelas e formulários), estilizada com `estilo.css`.
- **Spring Boot:** gerenciamento dos objetos (injeção de dependências) e configuração da aplicação.
- **Spring Data JPA / Hibernate:** persistência e acesso aos dados.
- **H2 Database:** banco de dados gravado em arquivo local.
- **Maven (Maven Wrapper):** gerenciamento de dependências, compilação e execução.
- **JUnit 5 e Mockito:** testes automatizados.

## Estrutura do projeto

```text
src/
├── main/
│   ├── java/com/equipe/Supermercado/
│   │   ├── exception/   # Exceções de regra de negócio
│   │   ├── model/       # Entidades (Produto, Movimentacao, TipoMovimentacao)
│   │   ├── repository/  # Acesso ao banco de dados
│   │   ├── service/     # Regras de negócio
│   │   ├── ui/          # Páginas da interface (Produtos, Cadastro, Reposição, Caixa)
│   │   ├── SupermercadoApplication.java  # Ponto de entrada
│   │   └── TelaPrincipal.java            # Janela principal JavaFX
│   └── resources/
│       ├── estilo.css                    # Estilos da interface
│       └── application.properties        # Configuração do banco
└── test/
    └── java/            # Testes automatizados (model e service)
```

## Pré-requisitos

- **JDK 25 ou superior** (confirme com `java -version`). A variável de ambiente `JAVA_HOME` deve apontar para esse JDK.
- **Git** (para clonar o repositório).
- **Ambiente gráfico**: o sistema abre uma janela, então não funciona em terminal sem interface (servidor, WSL sem suporte gráfico etc.).
- **Conexão com a internet** na primeira execução, para o Maven baixar as dependências.

Não é preciso instalar o Maven: o projeto já inclui o Maven Wrapper (`mvnw` / `mvnw.cmd`).

## Como compilar e executar

1. Clone o repositório:

   ```bash
   git clone https://github.com/vit0rkk/Controle-Produtos-Supermercado.git
   ```

2. Entre na pasta do projeto:

   ```bash
   cd Controle-Produtos-Supermercado
   ```

   > Se você baixou o projeto em **.zip** em vez de clonar, extraia e entre na pasta que contém o arquivo `pom.xml` (o Windows costuma criar uma pasta dentro de outra). Use `ls` (ou `dir`) para conferir que `mvnw`, `mvnw.cmd` e `pom.xml` aparecem na listagem.

   > **Qual comando usar no Windows?** No **CMD ou PowerShell**, use `mvnw.cmd ...`. No **Git Bash** (terminal do VS Code com MINGW64), use `./mvnw ...`, igual ao Linux. No Git Bash, escrever só `mvnw.cmd` dá "command not found"; o correto seria `./mvnw.cmd`.

3. **Compile** o projeto (baixa as dependências e compila o código):

   **Linux / macOS:**
   ```bash
   chmod +x mvnw      # só na primeira vez, se der "permission denied"
   ./mvnw clean compile
   ```

   **Windows (CMD ou PowerShell):**
   ```bash
   mvnw.cmd clean compile
   ```

   Ao final deve aparecer `BUILD SUCCESS`.

4. **Execute** a aplicação (a janela do sistema será aberta):

   **Linux / macOS:**
   ```bash
   ./mvnw spring-boot:run
   ```

   **Windows:**
   ```bash
   mvnw.cmd spring-boot:run
   ```

   Para encerrar, feche a janela (ou pressione `Ctrl + C` no terminal).

> O comando `spring-boot:run` já compila o que for necessário, então o passo 3 serve para conferir se o projeto compila sem erros.

### Problemas comuns

| Mensagem / sintoma | Causa e solução |
|---|---|
| `JAVA_HOME not found` / `JAVA_HOME is not defined correctly` | Defina `JAVA_HOME` apontando para a pasta do JDK 25+. |
| `release version 25 not supported` ou `invalid target release` | O JDK instalado é mais antigo que o 25. Instale o JDK 25 ou superior. |
| `Permission denied` ao rodar `./mvnw` | Execute `chmod +x mvnw`. |
| `./mvnw: No such file or directory` ou `mvnw.cmd: command not found` | Você não está na pasta do projeto. Use `ls` e entre (`cd`) na pasta que contém `pom.xml` e `mvnw`. |
| Erro de conexão ao baixar dependências | Verifique a internet/proxy; o Maven precisa acessar o Maven Central na primeira execução. |
| Nenhuma janela aparece / erro de display | O computador precisa de ambiente gráfico. |
| `Database may be already in use` | O sistema já está aberto em outra janela. Feche-o antes de abrir de novo. |

## Testes automatizados

Para executar os testes do projeto:

**Linux / macOS:**
```bash
./mvnw test
```

**Windows:**
```bash
mvnw.cmd test
```

Os testes verificam o comportamento da entidade `Produto` e dos serviços: validações de cadastro (nome, código, preço, estoque e código duplicado), reposição de estoque, registro de movimentações de entrada e saída, quantidades inválidas (nula, zero ou negativa) e tentativas de venda sem estoque suficiente. O teste de contexto da aplicação usa um banco H2 **em memória**, sem alterar os dados reais.

## Banco de dados

O projeto usa o H2, gravado em arquivo local. Na primeira execução, os arquivos `dados_supermercado.mv.db` (e arquivos auxiliares) são criados **na pasta de onde a aplicação foi iniciada**, e as tabelas `produtos` e `movimentacoes` são criadas automaticamente.

- **Zerar os dados:** feche a aplicação e apague os arquivos `dados_supermercado*`.
- **Ver as tabelas:** o sistema não possui mais console web. Com a aplicação **fechada**, use uma ferramenta como DBeaver ou o DataGrip com estas configurações:
  - **JDBC URL:** `jdbc:h2:file:./dados_supermercado` (ajuste o caminho para a pasta do projeto)
  - **Usuário:** `sa`
  - **Senha:** vazia.

## Regras de negócio principais

- O código de barras é único; nome, código e preço são obrigatórios, e o preço deve ser maior que zero.
- O estoque inicial não pode ser negativo; se for maior que zero, é registrada uma movimentação de ENTRADA.
- Na reposição, o produto precisa estar cadastrado e a quantidade deve ser maior que zero; cada reposição soma ao estoque e registra uma movimentação de ENTRADA.
- Na venda, a quantidade deve ser maior que zero e não pode superar o estoque disponível; cada venda registra uma movimentação de SAIDA.
- O produto é bloqueado no banco durante a venda, evitando que duas vendas simultâneas ultrapassem o estoque.
- O preço pode ser digitado no formato brasileiro (`12,50` ou `1.234,50`).

## Equipe

| Integrante | Responsabilidade |
|---|---|
| Bruno Costa Amorim | Modelagem e banco de dados |
| João Pedro Sousa dos Santos | Cadastro |
| Ana Cecília da Silva Ferreira | Operações |
| Jorge Felipe Oliveira Andrade | Frontend |
| Vitor Hugo Martins de Moraes | Git e testes |

---

Projeto acadêmico desenvolvido para aplicar conceitos de programação orientada a objetos, organização em camadas, persistência de dados e testes automatizados.
