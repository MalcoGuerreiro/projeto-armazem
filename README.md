# Projeto Armazém

![Java](https://img.shields.io/badge/Java-17-orange) ![JavaFX](https://img.shields.io/badge/JavaFX-17.0.12-blue) ![Maven](https://img.shields.io/badge/Maven-3.x-red) ![Status](https://img.shields.io/badge/Status-Concluído-brightgreen)

Sistema desktop de gerenciamento de armazéns, estoques e pedidos, desenvolvido como projeto bimestral da disciplina de **Programação 2**, do curso de Engenharia da Computação do Centro Universitário do Estado do Pará (CESUPA).

O objetivo é aplicar conceitos de programação orientada a objetos a um sistema que integra regras de negócio, persistência local de dados e uma interface gráfica para dois perfis de usuário: gerente e cliente.

**Professor:** Pedro Girotto · **Ano:** 2026 · **Versão:** 2.2 (final)

## Funcionalidades

### Gerente

- Cadastro de armazém com endereço e capacidade máxima em quilogramas.
- Cadastro, edição, remoção e reabastecimento de alimentos, bebidas e eletrônicos.
- Códigos sequenciais de produtos por armazém.
- Controle de capacidade, estoque mínimo e validade de perecíveis.
- Alertas de produtos vencidos ou com estoque baixo.

### Cliente

- Cadastro, login e seleção de armazém.
- Consulta de produtos disponíveis e respectivos detalhes.
- Inclusão e remoção de itens do pedido.
- Cálculo de valores, taxas de manuseio, embalagem especial e tempo estimado de separação.
- Finalização de pedidos com baixa de estoque e consulta ao histórico.

## Interface gráfica

As telas foram desenvolvidas com JavaFX diretamente em código Java, sem FXML ou Scene Builder.

### Login

![Tela de login](docs/capturas/login.png)

### Gerenciamento de estoque

![Tela de gerente](docs/capturas/gerente-estoque.png)

### Pedidos do cliente

![Tela de cliente](docs/capturas/cliente-pedidos.png)

## Tecnologias e conceitos

- **Java 17:** lógica de negócio e programação orientada a objetos.
- **JavaFX 17.0.12:** interface gráfica.
- **Apache Maven:** compilação, dependências e execução.
- **Serialização de objetos:** persistência local em arquivo.
- **UML:** representação das classes e seus relacionamentos.

O projeto utiliza encapsulamento, abstração, herança, polimorfismo, interfaces, composição, agregação, sobrecarga e tratamento de exceções. A lógica de negócio é independente do JavaFX; os controladores fazem a interação entre o usuário e o modelo.

## Diagrama de classes

![Diagrama de classes do Projeto Armazém](docs/diagrama-uml.svg)

O diagrama representa as principais classes do modelo de negócio, sem detalhar todos os métodos auxiliares ou as classes de interface gráfica. O arquivo vetorial [SVG](docs/diagrama-uml.svg) e o código-fonte [DOT](docs/diagrama-uml.dot) estão disponíveis na pasta de documentação.

## Como executar

### Pré-requisitos

- JDK 17 ou 21 (compilação configurada para Java 17).
- Apache Maven 3.x.
- Conexão à internet na primeira execução para baixar dependências e plugins.

Baixe ou clone este repositório e abra um terminal na pasta que contém `pom.xml`. Verifique a instalação:

```bash
java -version
javac -version
mvn -version
```

Execute:

```bash
mvn
```

O Maven compila a aplicação, cria o JAR, copia as dependências e inicia a classe `Main`. Não é necessário instalar JavaFX separadamente. Nesta versão, o comando `mvn javafx:run` não se aplica.

### Primeiros passos

1. Cadastre uma conta com perfil Gerente e entre no sistema.
2. Cadastre um armazém e seus produtos. Salve as alterações.
3. Cadastre outra conta, com perfil Cliente.
4. Escolha o armazém, adicione produtos ao pedido e confira o total e a espera estimada.
5. Finalize o pedido e confira o histórico. Volte ao perfil de gerente para verificar o estoque atualizado.

## Estrutura do projeto

```text
projeto-armazem/
├── src/
│   ├── main/java/       # Classes de negócio, persistência e JavaFX
│   └── test/java/       # TesteModelo.java
├── docs/
│   ├── capturas/        # Imagens da aplicação
│   ├── diagrama-uml.svg
│   └── diagrama-uml.dot
├── pom.xml
├── .gitignore
├── GUIA-ESTUDO.md
├── EXPLICACAO-IMPORTS-E-NOVIDADES.md
├── resultado-testes.txt
└── README.md
```

As 22 classes e interfaces da aplicação estão diretamente em `src/main/java`, sem declaração de pacote. Os controladores JavaFX são `LoginController`, `GerenteController` e `ClienteController`. `Main` e `App` inicializam a aplicação, e `ArquivoDados` realiza a leitura e gravação dos dados.

## Regras de negócio

| Regra | Implementação |
| --- | --- |
| RN01 | Validação de atributos e dados de entrada. |
| RN02 | Atribuição de códigos sequenciais aos produtos. |
| RN03 | Verificação da capacidade do armazém. |
| RN04 | Controle de validade, disponibilidade e estoque baixo. |
| RN05 | Taxas de manuseio por tipo de produto, por polimorfismo. |
| RN06 | Embalagem especial de R$ 4 por unidade para produtos que implementam `Fragil`. |
| RN07 | Validação de quantidades e soma de itens repetidos. |
| RN08 | Cálculo do valor total e do tempo de separação. |
| RN09 | Validação de todos os itens antes da baixa de estoque; bloqueio de alterações após a finalização. |
| RN10 | Persistência local de usuários, armazéns, produtos e pedidos. |

## Testes

O arquivo `TesteModelo.java` contém 45 verificações do modelo, incluindo autenticação, validações, capacidade, estoque, taxas, pedidos e persistência. Todas passaram na verificação da versão final do código. O teste utiliza um método `main`, sem JUnit, e não é executado automaticamente por `mvn test`.

No Windows (PowerShell), na raiz do projeto:

```powershell
$arquivos = Get-ChildItem src/main/java/*.java | Where-Object { $_.Name -notmatch '^(Main|App|Tela|.*Controller)\.java$' }
New-Item -ItemType Directory -Force target/teste | Out-Null
javac -encoding UTF-8 --release 17 -d target/teste $arquivos.FullName src/test/java/TesteModelo.java
java -cp target/teste TesteModelo
```

As capturas de tela demonstram a execução da interface gráfica no ambiente da equipe. Os testes do modelo não substituem testes da interface.

## Persistência e limitações

Os dados são gravados localmente no arquivo `dados-v2.ser`, excluído do versionamento pelo `.gitignore`. Utilize os botões de salvamento para preservar alterações de estoque.

Este é um projeto acadêmico, não destinado a produção. As senhas são armazenadas sem hash ou criptografia; utilize apenas senhas fictícias. Não abra arquivos serializados de terceiros. Não há banco de dados, controle individual de lotes ou gravação transacional. Cada gerente possui um armazém, e cada produto perecível possui uma única data de validade.

## Integrantes

| Integrante | Contribuição |
| --- | --- |
| Kilian Soares Vacher | Desenvolvimento da lógica e implementação em Java. |
| Malco dos Santos Guerreiro | Desenvolvimento da lógica e implementação em Java. |
| Salim Fraiha Braga | Desenvolvimento da interface gráfica em JavaFX. |

Projeto bimestral de Programação 2 — Engenharia da Computação — CESUPA, 2026.

**Status:** concluído.
