# Guia de estudo por etapas — V2

Objetivo: você conseguir explicar a lógica sem decorar o JavaFX inteiro. Faça cada etapa na ordem e abra os arquivos indicados. Os exemplos de referência são as listas Aula 14 (cinema e catálogo de mídia), Aula 15 (Ligavel e loja de pagamentos) e a revisão Java (questões 1 a 4).

## Etapa 1 — Executar

Siga o README. Extraia em pasta nova, abra o pom.xml na raiz e use `mvn`. Cadastre gerente e cliente separados. A tela do cliente só mostra armazéns que o gerente cadastrou.

## Etapa 2 — Interfaces Fragil e GerenciavelEstoque

Abra `Fragil.java` e `GerenciavelEstoque.java`. Uma interface determina quais métodos precisam existir. Assim como Ligavel em Lampada e Ventilador, Fragil está em Bebida e Eletronico, classes de ramos diferentes. GerenciavelEstoque define adicionar, atualizar, remover e buscar. Armazem implementa. O GerenteController guarda `GerenciavelEstoque estoque = armazem` (atribuição feita no método mostrar) e chama os métodos pelo contrato.

## Etapa 3 — Produto

Abra `Produto.java`. Todos os produtos têm código, nome, descrição, preço, peso, estoque, estoque mínimo e tempo de separação. `private` protege os atributos. Getters leem e setters validam antes de modificar. O construtor padrão usa `this(...)` para chamar o parametrizado com valores válidos. O parametrizado chama os setters. Código começa em 0 (não cadastrado) e somente a operação do armazém atribui um código real. `getPesoTotal()` multiplica peso por quantidade; `estoqueBaixo()` retorna um boolean. Métodos abstratos são obrigatórios nas filhas concretas.

Pergunta: por que Produto é abstrata? Porque não existe produto genérico para cadastrar: só Alimento, Bebida e Eletronico.

## Etapa 4 — ProdutoPerecivel e subclasses

Abra `ProdutoPerecivel.java`, `Alimento.java`, `Bebida.java`, `Eletronico.java`. ProdutoPerecivel adiciona data de validade e temperatura; Alimento e Bebida herdam dela. Eletronico herda diretamente de Produto. Os construtores chamam `super(...)` para reaproveitar validações. ProdutoPerecivel reaproveita detalhesBasicos de Produto; Alimento e Bebida chamam `super.exibirDetalhes()` e acrescentam dados. Eletronico usa `super.detalhesBasicos()`.

Taxa de Alimento = preço × 0,02; Bebida × 0,03; Eletronico × 0,05. Cada classe sobrescreve calcularTaxaManuseio. O código chama o método em uma variável do tipo Produto sem if para decidir a porcentagem. `getTipo()` funciona da mesma forma. O `instanceof` serve só para recursos específicos (como validade e volume), não para calcular porcentagem.

Sobrecarga: `reabastecer(int)` existe em Produto; `reabastecer(int, LocalDate)` existe em ProdutoPerecivel. A segunda versão chama a primeira com `super.reabastecer` e ajusta a validade. Uma única data por produto, mantendo a mais próxima enquanto há estoque antigo.

## Etapa 5 — Usuários e endereço

Abra `Usuario.java`, `Cliente.java`, `GerenteArmazem.java`, `Endereco.java`. Usuario é abstrata e contém nome, e-mail e senha. Cliente e GerenteArmazem herdam; cada um tem dois construtores e implementa getPerfil. GerenteArmazem tem referência para o armazém que gerencia. Endereco tem rua, número e cidade. Armazem cria o seu endereço dentro de setEndereco: composição. O gerente não cria o endereço por conta própria.

## Etapa 6 — Armazem

Abra `Armazem.java`. A lista ArrayList<Produto> contém todos os tipos (upcast). O código do produto é atribuído com proximoCodigo, que começa em 1 e aumenta apenas depois da validação. O método buscarProduto percorre a lista, compara o código e retorna o objeto ou null. O método verificarCapacidade recusa se o peso resultante ultrapassa o limite.

- Cadastro: peso ocupado + peso total do novo produto.
- Edição: peso ocupado - peso total antigo + peso total novo. Primeiro valida um objeto temporário construído com os campos digitados; só depois atualiza os dados do antigo para preservar o código e a referência. Isso evita alterar parcialmente o produto quando algum dado falhar.
- Reabastecimento: peso ocupado + peso unitário × quantidade nova. Para perecíveis, a sobrecarga recebe validade e usa downcast para acessar o método específico.
- Remoção: encontra o produto e remove da lista. Não reutiliza código.
- Disponibilidade: retorna uma nova lista apenas com produtos não vencidos e quantidade maior que zero.

Exemplo: capacidade 100 kg, ocupados 76 kg; cabem mais 24 kg. Não aceite entrada de 30 kg.

## Etapa 7 — ItemPedido e Pedido

Abra `ItemPedido.java` e `Pedido.java`. Pedido referencia Cliente e Armazem (agregação) e cria seus ItemPedido por `new ItemPedido(produto, quantidade)` (composição). ItemPedido referencia o produto existente (agregação).

`Pedido.calcularTaxaEmbalagem`: usa `instanceof Fragil`, faz downcast para Fragil e chama o método da interface; não pergunta se é Bebida ou Eletronico. `ItemPedido.calcularValor`: soma preço + manuseio + embalagem e multiplica pela quantidade. `Pedido.calcularTotal`: percorre a lista e soma. `calcularTempoEspera` soma minutos por unidade × quantidade de cada item.

Exemplo oficial:
- Arroz: (25 + 0,50) × 10 = 255.
- Monitor: (800 + 40 + 4) × 2 = 1.688.
- Total = 1.943 reais; tempo = 10 × 2 + 2 × 5 = 30 minutos.

Ao adicionar repetidamente o mesmo produto, soma a quantidade no item existente. Ao finalizar, primeiro percorre TODOS os itens para validar disponibilidade, estoque e validade; se algum falhar, não baixa nada. Depois percorre todos de novo e baixa o estoque. Antes de baixar, `congelar()` guarda o valor e tempo calculados para que o histórico não mude quando o gerente editar o preço. Status passa de ABERTO a FINALIZADO. Métodos de alteração consultam verificarAberto.

Pergunta: por que dois laços na finalização? Se baixássemos o primeiro item antes de verificar o segundo, poderíamos retirar estoque de um pedido que deveria ser recusado.

## Etapa 8 — DadosSistema e ArquivoDados

DadosSistema centraliza as três listas (usuarios, armazens, pedidos). Cadastro verifica e-mail duplicado. Login percorre a lista e compara e-mail e senha. abrirPedido procura um pedido ABERTO do cliente naquele armazém; cria um se não existir. ArquivoDados grava e lê esse objeto completo. O PDF exige recarregar dados ao iniciar; sem essa parte, RN10 não estaria atendida. Estude o capítulo de serialização no arquivo EXPLICACAO-IMPORTS-E-NOVIDADES.md.

## Etapa 9 — App e Tela

Main chama App.main(args) e é a classe de entrada do Maven. App herda Application. start recebe a janela, lê o arquivo, abre a tela inicial. App.mostrar muda a Scene. Tela possui métodos pequenos para grade, campo, alerta, conversão de texto e confirmação. Todas as regras de negócio estão nas outras classes. Estude o capítulo JavaFX do Markdown de imports.

## Etapa 10 — LoginController

`mostrarLogin` cria o formulário e define o evento dos botões. `entrar()` chama autenticar do modelo e verifica se o usuário é GerenteArmazem ou Cliente (casting para passar o tipo correto ao controlador). `cadastrar()` constrói o objeto conforme perfil selecionado, cadastra e salva. `try/catch` mostra a mensagem do erro; não repete a validação de e-mail ou senha.

## Etapa 11 — GerenteController

- Se o gerente não tem armazém, mostra cadastro do armazém. Se já tem, mostra estoque.
- mostrarEstoque cria as caixas de seleção, grade, botões e lista.
- atualizarCampos limpa apenas os componentes do formulário específico e insere os campos exigidos para o tipo.
- lerFormulario lê os textos, converte os números e instancia a classe de produto correta (é necessário escolher qual objeto criar).
- cadastrarProduto e editarProduto delegam ao contrato GerenciavelEstoque.
- carregarProduto preenche os campos com getters e downcast para dados específicos. Para editar, é preciso selecionar e clicar em Carregar para editar. O tipo fica desabilitado para evitar transformar a classe do objeto.
- reabastecerProduto chama o método apropriado do Armazem; o `instanceof` é necessário para acessar a sobrecarga de validade.
- atualizarLista limpa os componentes visuais e percorre os produtos do modelo, preenchendo a lista principal e os avisos. Os avisos ficam em área própria destacada em vermelho.
- salvar e sair gravam os dados com App.salvar().

Não decore os métodos de layout: entenda principalmente o caminho botão → método do controlador → modelo → atualização da tela.

## Etapa 12 — ClienteController

O ComboBox recebe os armazéns; abrirArmazem obtém a escolha e chama DadosSistema.abrirPedido. adicionarItem pega o produto selecionado e quantidade digitada e chama Pedido.adicionarItem. removerItem e finalizarPedido delegam ao modelo. atualizarTela refaz as listas visuais, exibe total e tempo chamando os cálculos do Pedido. Histórico mostra pedidos finalizados, preservados no arquivo.

## Etapa 13 — Testar e defender

Siga os testes no README. Confira o diagrama UML na pasta docs; setas triangulares são herança/implementação, losangos cheios são composição, vazios são agregação. Explique as duas interfaces e por que não calcular taxas com if/instanceof. Demonstre um cadastro inválido, capacidade excedida, um estoque baixo e o exemplo do pedido. Salve, feche e abra novamente para mostrar RN10. Leia o código de Produto, Armazem, Pedido e ItemPedido com mais atenção; as classes da interface não precisam ser decoradas linha por linha.

O código do modelo foi compilado e 45 testes passaram. A execução da interface depende de testar o JavaFX no seu computador. O projeto está em uma única pasta de código-fonte, sem packages, e o arquivo de testes é opcional.


## Inicialização V2.2 — um comando

Digite `mvn` na pasta do pom.xml. O `defaultGoal` manda limpar `target`, compilar, criar `target/armazem.jar`, copiar as dependências JavaFX para `target/lib` e executar a classe `Main` com o JAR e as bibliotecas no classpath. O separador `${path.separator}` é `;` no Windows e `:` no Linux. `Main` chama `App.main(args)`. Não há imports novos, packages, FXML ou alterações no modelo. O plugin `javafx-maven-plugin` foi removido; não use `mvn javafx:run`. O plugin exec roda o Java em um processo separado. O primeiro uso pode baixar plugins adicionais do Maven. A configuração é baseada na documentação do Maven e do Exec Maven Plugin, mas a execução completa da GUI não foi validada neste ambiente.

Referências: https://maven.apache.org/pom.html e https://www.mojohaus.org/exec-maven-plugin/examples/example-exec-for-java-programs.html
