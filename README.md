# Estoque Fácil – Sistema de Controle de Estoque

Projeto desenvolvido em Java com o objetivo de facilitar o gerenciamento de produtos e o controle de estoque. O sistema possui uma interface gráfica desktop que permite cadastrar, consultar, editar e remover produtos, além de registrar entradas e saídas de mercadorias.

A aplicação foi desenvolvida utilizando **Java Swing**, com organização do código em classes e camadas responsáveis pela interface, regras de negócio e armazenamento dos dados.

## Funcionalidades

- Cadastro de produtos.
- Consulta e listagem dos produtos cadastrados.
- Edição das informações dos produtos.
- Remoção de produtos.
- Registro de entradas de estoque, aumentando a quantidade disponível.
- Registro de saídas de estoque, diminuindo a quantidade disponível.
- Pesquisa de produtos.
- Filtro para identificar produtos com estoque baixo.
- Indicadores com a quantidade de produtos, valor total em estoque e produtos com estoque baixo ou zerado.
- Salvamento automático das informações em arquivo CSV.

## Tecnologias utilizadas

- **Java:** linguagem de programação utilizada no desenvolvimento do sistema.
- **Java Swing:** biblioteca utilizada para criar a interface gráfica, incluindo janelas, painéis, botões, campos de texto e tabelas.
- **Java AWT:** utilizado como suporte para elementos visuais, cores, fontes e organização dos componentes.
- **CSV:** formato de arquivo utilizado para armazenar os dados dos produtos localmente.
- **JDK:** ambiente necessário para compilar e executar a aplicação.

## Estrutura do projeto

       Controle-Produtos-Supermercado/estoque/
│       ├── Main.java                  # Inicialização do sistema
│       ├── model/
│       │   └── Produto.java           # Representação dos produtos
│       ├── service/
│       │   └── EstoqueService.java    # Regras de negócio do estoque
│       ├── storage/
│       │   └── ProdutoRepository.java # Armazenamento dos produtos
│       └── ui/
│           └── EstoqueFrame.java      # Interface gráfica
├── EstoqueFacil.jar                   # Aplicação empacotada
└── README.md                          # Documentação do projeto
```

## Pré-requisitos

- **JDK 17 ou superior:** necessário para compilar e executar o projeto.
- **Windows, Linux ou macOS:** sistema operacional compatível com Java e interface gráfica.
- **Ambiente gráfico:** necessário para abrir as janelas da aplicação.

Para verificar se o Java está instalado, utilize o comando:

```bash
java -version
```

Para verificar o compilador:

```bash
javac -version
```

## Como compilar e executar

### 1. Obter o projeto

Clone o repositório ou baixe os arquivos do projeto e extraia para uma pasta.

### 2. Entrar na pasta do projeto

Abra o terminal na pasta principal do Estoque Fácil, onde estão os arquivos `Compilar.bat` e `Iniciar.bat`.

### 3. Compilar o projeto

No Windows, execute:

```powershell
.\Compilar.bat
```

Também é possível compilar manualmente utilizando:

```powershell
javac -d bin (Get-ChildItem -Recurse -Filter *.java).FullName
```

Esse comando compila os arquivos Java e coloca os arquivos `.class` gerados dentro da pasta `bin`.

### 4. Executar o sistema

Após a compilação, execute:

```powershell
java -cp bin Controle-Produtos-Supermercado.estoque.Main
```

Outra opção no Windows é utilizar:

```powershell
.\Iniciar.bat
```

### 5. Executar pelo arquivo JAR

O projeto também possui uma versão empacotada em formato JAR.

Para executar:

```powershell
java -jar EstoqueFacil.jar
```

## Armazenamento dos dados

O Estoque Fácil utiliza arquivos CSV para armazenar as informações dos produtos, dispensando a necessidade de instalar ou configurar um banco de dados externo.

Os dados são salvos localmente no computador, no caminho:

```text
C:\Users\SEU_USUARIO\EstoqueFacil\produtos.csv
```

O sistema realiza o salvamento automático das alterações, permitindo que os produtos cadastrados permaneçam disponíveis após fechar e abrir novamente a aplicação.

## Organização do sistema

O projeto foi organizado em classes com responsabilidades específicas:

- **Produto:** representa os produtos cadastrados e suas informações.
- **EstoqueService:** concentra as regras de negócio e as operações relacionadas ao estoque.
- **ProdutoRepository:** responsável pelo armazenamento e recuperação dos dados dos produtos.
- **EstoqueFrame:** responsável pela interface gráfica e pela interação com o usuário.
- **Main:** classe responsável por iniciar a aplicação.

Essa organização facilita a manutenção do código e separa a interface gráfica das regras de negócio e do armazenamento dos dados.

## Testes

O projeto possui uma classe de testes chamada `TesteEstoque.java`, utilizada para verificar o funcionamento das principais operações e regras de negócio do sistema.

Os testes podem ser executados conforme as instruções de compilação e execução da classe de testes.

## Objetivo acadêmico

O Estoque Fácil foi desenvolvido com o objetivo de aplicar conceitos de **Programação Orientada a Objetos**, como classes, objetos, atributos, métodos, encapsulamento e separação de responsabilidades.

Além disso, o projeto permite colocar em prática conhecimentos de Java Swing para construção de interfaces gráficas, tratamento de eventos e manipulação de arquivos para persistência de dados.

---

**Estoque Fácil** – Sistema desktop de controle e gerenciamento de estoque desenvolvido em Java.