# Imports e recursos novos — Projeto Armazém V2

Este arquivo serve para você explicar tudo que foge das listas de Programação 2. Não precisa decorar todos os métodos JavaFX. Entenda o objetivo de cada classe, o que entra e o que sai. Os exemplos isolados aqui são didáticos; não é preciso colá-los no projeto.

## 1. O que já é da faculdade

O cronograma e as listas Aula 14 e Aula 15 trabalham classes, atributos privados, construtores, sobrecarga, herança, composição, agregação, classes abstratas, polimorfismo, interfaces, casting e ArrayList. O projeto usa esses conceitos com `if`, `else`, `for` e métodos normais. Não usamos `package`, stream, `filter`, `map`, expressão ternária, referência `::`, classe anônima, reflexão, banco de dados, FXML, biblioteca externa de persistência ou imports `*`.

`import` não instala uma biblioteca: permite escrever o nome simples de uma classe que existe na biblioteca. Classes do próprio projeto estão no mesmo diretório e não precisam de import. A palavra `package` é opcional nesta aplicação. O Maven preserva a estrutura `src/main/java` e baixa JavaFX.

## 2. Todos os imports fora do JavaFX

| Import | Onde e para quê |
|---|---|
| `java.util.ArrayList` | Armazem, Pedido e DadosSistema: listas de objetos. Já aparece nas suas listas. |
| `java.time.LocalDate` | ProdutoPerecivel, Alimento, Bebida, Armazem, GerenteController: representa a validade (sem hora). O PDF exige sobrecarga com LocalDate. |
| `java.io.Serializable` | Produto, Usuario, Endereco, Armazem, ItemPedido, Pedido e DadosSistema: permite salvar objetos. |
| `java.io.File` | ArquivoDados: verificar se o arquivo já existe. TesteModelo também usa para apagar só o arquivo de teste. |
| `java.io.FileInputStream` | ArquivoDados: abre o arquivo para leitura de bytes. |
| `java.io.FileOutputStream` | ArquivoDados: abre/cria o arquivo para gravação. |
| `java.io.ObjectInputStream` | ArquivoDados: reconstrói objetos a partir do arquivo. |
| `java.io.ObjectOutputStream` | ArquivoDados: transforma e grava os objetos no arquivo. |
| `java.io.IOException` | ArquivoDados e App: informa uma falha de entrada/saída (arquivo bloqueado, espaço insuficiente etc.). |

### 2.1. LocalDate

```java
LocalDate hoje = LocalDate.now();
LocalDate validade = LocalDate.of(2027, 12, 30);
if (validade.isBefore(hoje)) {
    System.out.println("Vencido");
}
```

- `now()` pega a data de hoje. `of(ano, mes, dia)` cria uma data específica.
- `isBefore(outraData)` retorna true se a primeira data for anterior à outra.
- `plusDays(30)` e `minusDays(1)` aparecem apenas nos testes para criar datas futuras/passadas.
- `equals` compara datas. Hoje ainda é válido: vencido significa uma data anterior a hoje.
- `DatePicker.getValue()` retorna um LocalDate; não precisamos converter manualmente o texto.

O método `reabastecer(int quantidade, LocalDate novaValidade)` é uma sobrecarga do método de Produto e está exigido no enunciado.

### 2.2. Serializable: guardar os objetos

Você já conhece `implements`. `Serializable` é uma interface da biblioteca Java sem métodos a implementar (interface marcadora). Indica que o Java pode transformar o objeto em bytes para salvar em arquivo. Se a classe pai implementa Serializable, as filhas também podem ser salvas. Todos os objetos que fazem parte dos dados precisam ser serializáveis. ArrayList, String e LocalDate já são.

```java
public class Endereco implements Serializable {
    private String rua;
    // outros atributos e métodos...
}
```

A gravação salva um objeto `DadosSistema` inteiro, incluindo suas listas de usuários, armazéns, produtos e pedidos. As referências entre eles são preservadas; isso é mais simples do que montar um CSV manualmente e reconstruir as relações. Não se grava nenhum botão ou janela.

### 2.3. Fluxo de gravação e leitura

```java
try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(nomeArquivo))) {
    saida.writeObject(dados);
}
```

1. FileOutputStream abre o arquivo.
2. ObjectOutputStream recebe esse arquivo aberto e sabe escrever objetos nele.
3. writeObject grava `dados` e os objetos alcançáveis por ele.
4. O `try` com parênteses fecha o recurso automaticamente quando termina (inclusive se houver erro). É o chamado try-with-resources; usamos para não esquecer de fechar o arquivo.

Na leitura, o raciocínio é o inverso:

```java
File arquivo = new File(nomeArquivo);
if (!arquivo.exists()) {
    return new DadosSistema();
}
try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(arquivo))) {
    return (DadosSistema) entrada.readObject();
}
```

`File` representa o caminho, não o conteúdo; `exists()` verifica se já existe. `readObject()` retorna `Object`, por isso o downcast para DadosSistema. A exceção ClassNotFoundException indica que a classe do objeto gravado não pôde ser encontrada. Ela é de java.lang (não precisa de import). Use apenas arquivos criados pela própria aplicação. O arquivo V2 não é compatível com V1.

## 3. Exceções: como avisar que um valor é inválido

A atividade exige que um valor inválido não altere o objeto e que a tela mostre um erro. Um `System.out.println` sozinho não permite ao controlador saber que a ação falhou. Aqui usamos uma exceção para interromper o método sem alterar o atributo.

```java
public void setPeso(double peso) {
    if (peso <= 0) {
        throw new IllegalArgumentException("Peso inválido.");
    }
    this.peso = peso;
}
```

A atribuição só é alcançada se o valor for válido. O construtor chama o setter: a mesma validação vale para ambos. `IllegalArgumentException` não precisa de import, pois é de `java.lang`.

No controlador:

```java
try {
    // operação que pode falhar
    estoque.adicionarProduto(produto);
    Tela.sucesso("Produto cadastrado!");
} catch (Exception erro) {
    Tela.erro(erro.getMessage());
}
```

- `try`: tenta realizar o código.
- `throw new`: cria e lança uma exceção imediatamente. O restante do bloco não executa.
- `catch`: recebe a exceção. `getMessage()` devolve a mensagem que você escreveu.
- `throws IOException`: avisa na assinatura que um método pode lançar esse erro para quem chamou. O controlador decide como informar.
- `NumberFormatException`: erro de conversão de texto para número; Tela converte esse erro em mensagem em português.
- `AssertionError`: utilizado exclusivamente pelo teste opcional para indicar resultado inesperado.

## 4. Outros métodos da biblioteca padrão (sem import)

| Recurso | Explicação |
|---|---|
| `String.trim()` | Retira espaços no início e fim. |
| `length()`, `contains()`, `isEmpty()` | Número de caracteres, presença de texto, texto vazio. |
| `equals()`, `equalsIgnoreCase()` | Comparam conteúdo; a segunda ignora maiúsculas e minúsculas. Para texto, não use `==`. |
| `==` entre objetos | Compara se as referências apontam para o mesmo objeto, útil para garantir que um produto pertence ao armazém correto. |
| `Double.parseDouble()`, `Integer.parseInt()` | Transformam String em double/int. |
| `replace(',', '.')` | Permite digitar 25,50 ou 25.50 em campo decimal. |
| `String.valueOf()` | Converte número em String para preencher TextField. |
| `String.format("%.2f", valor)` | Formata um número com duas casas decimais para exibir na tela; não altera o valor calculado. O separador depende do idioma do computador. |
| `Double.isFinite()` | Recusa NaN e infinito (valores especiais que não representam números reais finitos). Valida junto com a comparação maior que zero. |
| `Integer.MAX_VALUE` | Maior valor de int; evita que somar muitas unidades ultrapasse o limite e vire número negativo. |
| `long` e `(long)` | Tipo inteiro com intervalo maior; permite calcular tempo e somar quantidades antes de confirmar se cabem no int. O cast de número é diferente do downcast de objeto. |
| `0.000000001` | Pequena tolerância usada só na comparação da capacidade porque double representa decimais de forma aproximada. |
| `Math.abs()` | Valor absoluto; só no teste, para comparar resultados double com pequena tolerância. |
| `toString()` | Método que transforma o objeto em texto para ser exibido. O JavaFX chama esse método para mostrar um produto ou armazém na lista. `@Override` é sobrescrita, como nas aulas. |
| `new ArrayList<Produto>(produtos)` | Cria outra lista com as mesmas referências. Assim remover uma posição da lista retornada não apaga diretamente uma posição da lista privada do armazém. Os produtos em si continuam sendo os mesmos objetos. |
| `list.contains(objeto)`, `remove`, `size`, `isEmpty` | Métodos de ArrayList: contém, remove, tamanho, lista vazia. |
| `return;` num método void | Encerra o método imediatamente sem devolver valor. |
| Método sem `public` ou `private` | Acesso padrão (default), assunto do cronograma; nesta aplicação todos os arquivos estão no mesmo pacote padrão. Usado em operações internas como `atribuirCodigo` e `congelar`. |
| `static` | Método pertence à classe: pode ser chamado como `Tela.erro(...)` ou `ArquivoDados.salvar(...)`, sem criar um objeto auxiliar. |

`getTipo()` é um método abstrato simples: cada produto retorna o nome do tipo. Permite ao formulário preencher a seleção correta. A taxa e os detalhes continuam polimórficos.

## 5. Todos os imports de JavaFX

JavaFX é obrigatório na atividade. Os imports abaixo aparecem apenas nas classes de interface. Não são necessários para compilar as classes do modelo.

| Import | Finalidade |
|---|---|
| `javafx.application.Application` | Superclasse de App; fornece launch e o método start. |
| `javafx.stage.Stage` | A janela do aplicativo. |
| `javafx.scene.Scene` | O conteúdo colocado dentro da janela. |
| `javafx.scene.Node` | Tipo pai dos componentes visuais; Tela.campo pode receber um TextField, ComboBox, DatePicker etc. por upcast. |
| `javafx.geometry.Insets` | Espaço interno na tela, para os elementos não ficarem colados à borda. |
| `javafx.scene.layout.VBox` | Organiza componentes verticalmente. |
| `javafx.scene.layout.HBox` | Organiza componentes horizontalmente. |
| `javafx.scene.layout.GridPane` | Organiza componentes em linhas e colunas, usado no formulário. |
| `javafx.scene.control.Label` | Texto de instrução, título, total ou aviso. |
| `javafx.scene.control.TextField` | Campo para digitar texto. |
| `javafx.scene.control.PasswordField` | Campo que oculta caracteres digitados da senha. |
| `javafx.scene.control.Button` | Botão clicável. |
| `javafx.scene.control.ComboBox` | Caixa de seleção (perfil, tipo do produto, voltagem, armazém). |
| `javafx.scene.control.DatePicker` | Calendário para escolher data de validade. |
| `javafx.scene.control.CheckBox` | Marca/desmarca uma opção booleana. |
| `javafx.scene.control.ListView` | Lista visual dos produtos, alertas ou itens do pedido. |
| `javafx.scene.control.ScrollPane` | Permite rolar a tela quando ela não cabe na janela. |
| `javafx.scene.control.Alert` | Janela de aviso, sucesso, erro ou confirmação. |
| `javafx.scene.control.ButtonType` | Identifica o botão OK ou Cancelar de uma confirmação. |

### 5.1. Janela, cena e layout

```java
VBox tela = new VBox(8);
Label texto = new Label("Nome");
TextField nome = new TextField();
tela.getChildren().add(texto);
tela.getChildren().add(nome);
Scene cena = new Scene(tela, 800, 600);
janela.setScene(cena);
janela.show();
```

A janela (Stage) contém uma Scene; a Scene contém o layout; o layout contém os controles. `new VBox(8)` coloca os elementos um abaixo do outro com 8 pixels de espaço. HBox faz lado a lado. GridPane usa `grade.add(componente, coluna, linha)`. `setHgap`/`setVgap` definem espaçamento. `getChildren()` retorna a coleção de componentes e `.addAll(...)` adiciona vários de uma vez. `setPadding(new Insets(12))` define a margem interna. `setPrefSize`, `setPrefWidth`, `setFitToWidth` sugerem o tamanho e ajustam a rolagem. `setStyle` recebe um pequeno texto de CSS, usado apenas para dar destaque vermelho aos alertas (sem arquivo CSS).

`App extends Application`: herança. `start(Stage stage)` é chamado pelo JavaFX depois de `launch(args)`. App guarda a janela e os dados e troca as telas usando `setScene`. O ScrollPane permite rolar se a janela for menor que os componentes.

### 5.2. Evento de clique (a única forma de lambda usada)

```java
Button cadastrar = new Button("Cadastrar produto");
cadastrar.setOnAction(e -> cadastrarProduto());
```

Significa: **quando o botão for acionado, chame cadastrarProduto()**. `e` é o evento recebido automaticamente; não precisamos ler nenhum dado dele. A seta `->` é uma expressão lambda. Ela evita precisar declarar uma classe de eventos ou implementar uma interface manualmente. O método de verdade continua sendo um método normal, com `if`, `try/catch` e chamadas ao modelo. Não usamos lambdas dentro do modelo nem lambda dentro de outra lambda.

### 5.3. Ler e alterar os componentes

| Método | Significado |
|---|---|
| `campo.getText()` | Lê o texto digitado. |
| `campo.setText("novo")`, `campo.clear()` | Escreve ou limpa o texto. |
| `combo.getItems().add(objeto)` | Acrescenta uma opção. |
| `combo.getValue()`, `setValue(valor)` | Lê ou altera a opção escolhida. Também vale para DatePicker. |
| `setPromptText("Selecione...")` | Texto de orientação quando ainda não escolheu nada. |
| `setDisable(true)` | Desabilita o tipo durante a edição, para não trocar a classe do produto. |
| `setEditable(false)` | No DatePicker, impede digitação livre para obrigar a escolher pelo calendário. |
| `check.isSelected()`, `setSelected(true)` | Lê ou marca a opção. |
| `lista.getItems().clear()` | Limpa a lista visual, não a lista do modelo. |
| `lista.getSelectionModel().getSelectedItem()` | Retorna o objeto selecionado, ou null se nenhum. |
| `clearSelection()` | Desmarca o item selecionado. |

O JavaFX usa uma lista observável internamente (`getItems()`), mas não precisamos importá-la, declará-la ou estudar listeners. Usamos apenas add e clear para atualizar a lista visual depois da operação.

### 5.4. Alert

```java
Alert alerta = new Alert(Alert.AlertType.ERROR);
alerta.setContentText("Estoque insuficiente");
alerta.showAndWait();
```

ERROR mostra erro, INFORMATION mostra sucesso/informações, CONFIRMATION pergunta se o usuário deseja continuar. `setHeaderText` define o cabeçalho. `showAndWait()` abre e aguarda a resposta. Na confirmação, `showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK` retorna true se a pessoa clicou OK. `orElse` significa que, se a resposta estiver vazia (a janela for fechada), consideramos Cancelar. Não precisamos importar ou declarar Optional.

## 6. Maven e arquivos que não são Java

`pom.xml` é a configuração do Maven, não é código da aplicação. Ele informa Java 17, a dependência javafx-controls, os plugins de compilação e execução e o nome `Main` da classe inicial. `mvn` limpa os compilados antigos e inicia a aplicação. A pasta target contém arquivos gerados. `.gitignore` lista o que não deve ir ao GitHub. Markdown (`.md`) é texto formatado para documentação. O UML foi desenhado com Graphviz; o programa não depende do Graphviz e você não precisa instalá-lo.

## 7. O que falar na defesa

"O núcleo usa somente os conceitos de POO da disciplina. Os recursos extras estão restritos à validação de erros, data de validade, persistência e GUI. JavaFX não calcula a compra nem a capacidade; essas regras ficam em Pedido, ItemPedido, Produto e Armazem. A classe ArquivoDados salva todos os objetos porque o enunciado exige persistência. Não há packages nem dependência externa além de JavaFX."


## Inicialização V2.2 — um comando

Digite `mvn` na pasta do pom.xml. O `defaultGoal` manda limpar `target`, compilar, criar `target/armazem.jar`, copiar as dependências JavaFX para `target/lib` e executar a classe `Main` com o JAR e as bibliotecas no classpath. O separador `${path.separator}` é `;` no Windows e `:` no Linux. `Main` chama `App.main(args)`. Não há imports novos, packages, FXML ou alterações no modelo. O plugin `javafx-maven-plugin` foi removido; não use `mvn javafx:run`. O plugin exec roda o Java em um processo separado. O primeiro uso pode baixar plugins adicionais do Maven. A configuração é baseada na documentação do Maven e do Exec Maven Plugin, mas a execução completa da GUI não foi validada neste ambiente.

Referências: https://maven.apache.org/pom.html e https://www.mojohaus.org/exec-maven-plugin/examples/example-exec-for-java-programs.html
