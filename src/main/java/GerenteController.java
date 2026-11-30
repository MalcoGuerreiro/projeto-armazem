import java.time.LocalDate;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;

public class GerenteController {
    private App app;
    private GerenteArmazem gerente;
    private Armazem armazem;
    private GerenciavelEstoque estoque;

    // Campos de cadastro do armazém.
    private TextField nomeArmazem = new TextField();
    private TextField rua = new TextField();
    private TextField numero = new TextField();
    private TextField cidade = new TextField();
    private TextField capacidadeMaxima = new TextField();

    // Campos comuns a todos os produtos.
    private ComboBox<String> tipo = new ComboBox<String>();
    private TextField nome = new TextField();
    private TextField descricao = new TextField();
    private TextField preco = new TextField();
    private TextField peso = new TextField();
    private TextField quantidade = new TextField();
    private TextField minimo = new TextField();
    private TextField tempo = new TextField();

    // Campos que dependem do tipo de produto.
    private GridPane especificos = Tela.grade();
    private DatePicker validade = new DatePicker();
    private TextField temperatura = new TextField();
    private TextField categoria = new TextField();
    private CheckBox organico = new CheckBox("Orgânico");
    private TextField volume = new TextField();
    private CheckBox alcoolica = new CheckBox("Alcoólica");
    private ComboBox<Integer> voltagem = new ComboBox<Integer>();
    private TextField garantia = new TextField();

    private ListView<Produto> lista = new ListView<Produto>();
    private ListView<String> alertas = new ListView<String>();
    private Label capacidade = new Label();
    private Label modo = new Label("Novo produto");
    private Produto produtoEmEdicao;
    private TextField quantidadeLote = new TextField();
    private DatePicker validadeLote = new DatePicker(LocalDate.now());

    public GerenteController(App app, GerenteArmazem gerente) {
        this.app = app;
        this.gerente = gerente;
    }

    public void mostrar() {
        armazem = gerente.getArmazem();
        if (armazem == null) {
            mostrarCadastroArmazem();
        } else {
            // Upcast: o armazém também é um GerenciavelEstoque.
            estoque = armazem;
            mostrarEstoque();
        }
    }

    private void mostrarCadastroArmazem() {
        GridPane grade = Tela.grade();
        Tela.campo(grade, 0, "Nome do armazém", nomeArmazem);
        Tela.campo(grade, 1, "Rua", rua);
        Tela.campo(grade, 2, "Número", numero);
        Tela.campo(grade, 3, "Cidade", cidade);
        Tela.campo(grade, 4, "Capacidade (kg)", capacidadeMaxima);
        Button cadastrar = new Button("Cadastrar armazém");
        Button sair = new Button("Voltar ao login");
        cadastrar.setOnAction(e -> cadastrarArmazem());
        sair.setOnAction(e -> app.mostrarLogin());
        VBox tela = Tela.coluna();
        tela.getChildren().addAll(new Label("Olá, " + gerente.getNome() + ". Cadastre seu armazém."),
                grade, new HBox(8, cadastrar, sair));
        app.mostrar(tela, "Cadastro de armazém");
    }

    private void cadastrarArmazem() {
        try {
            Armazem novo = new Armazem(nomeArmazem.getText(), rua.getText(), numero.getText(),
                    cidade.getText(), Tela.decimal(capacidadeMaxima));
            app.getDados().cadastrarArmazem(gerente, novo);
            app.salvar();
            Tela.sucesso("Armazém cadastrado!");
            mostrar();
        } catch (Exception erro) {
            Tela.erro(erro.getMessage());
        }
    }

    private void mostrarEstoque() {
        tipo.getItems().add("Alimento");
        tipo.getItems().add("Bebida");
        tipo.getItems().add("Eletrônico");
        voltagem.getItems().add(110);
        voltagem.getItems().add(220);
        voltagem.setValue(110);
        tipo.setValue("Alimento");
        tipo.setOnAction(e -> atualizarCampos());
        validade.setEditable(false);
        validadeLote.setEditable(false);
        atualizarCampos();

        GridPane grade = Tela.grade();
        Tela.campo(grade, 0, "Tipo", tipo);
        Tela.campo(grade, 1, "Nome", nome);
        Tela.campo(grade, 2, "Descrição", descricao);
        Tela.campo(grade, 3, "Preço (R$)", preco);
        Tela.campo(grade, 4, "Peso unitário (kg)", peso);
        Tela.campo(grade, 5, "Quantidade", quantidade);
        Tela.campo(grade, 6, "Estoque mínimo", minimo);
        Tela.campo(grade, 7, "Separação (min/un.)", tempo);

        Button novo = new Button("Novo / Limpar");
        Button cadastrar = new Button("Cadastrar produto");
        Button editar = new Button("Salvar edição");
        Button carregar = new Button("Carregar para editar");
        Button remover = new Button("Remover selecionado");
        Button detalhes = new Button("Ver detalhes");
        Button reabastecer = new Button("Reabastecer selecionado");
        Button salvar = new Button("Salvar alterações");
        Button sair = new Button("Salvar e sair");
        novo.setOnAction(e -> limparFormulario());
        cadastrar.setOnAction(e -> cadastrarProduto());
        editar.setOnAction(e -> editarProduto());
        carregar.setOnAction(e -> carregarProduto());
        remover.setOnAction(e -> removerProduto());
        detalhes.setOnAction(e -> verDetalhes());
        reabastecer.setOnAction(e -> reabastecerProduto());
        salvar.setOnAction(e -> salvar());
        sair.setOnAction(e -> sair());

        GridPane lote = Tela.grade();
        Tela.campo(lote, 0, "Quantidade do lote", quantidadeLote);
        Tela.campo(lote, 1, "Validade (perecíveis)", validadeLote);
        VBox esquerda = new VBox(8, modo, grade, especificos,
                new HBox(6, novo, cadastrar, editar), new Label("Reabastecimento"), lote, reabastecer);
        lista.setPrefSize(620, 290);
        alertas.setPrefSize(620, 115);
        alertas.setStyle("-fx-border-color: #a00000;");
        Label tituloAlertas = new Label("ATENÇÃO: produtos vencidos ou com estoque baixo");
        tituloAlertas.setStyle("-fx-text-fill: #a00000; -fx-font-weight: bold;");
        VBox direita = new VBox(8, capacidade, new Label("Produtos cadastrados"), lista,
                new HBox(6, carregar, detalhes, remover), tituloAlertas, alertas, salvar);
        VBox tela = Tela.coluna();
        tela.getChildren().addAll(new HBox(10, new Label("Gerente: " + gerente.getNome()
                + " | " + armazem.getNome()), sair), new HBox(15, esquerda, direita));
        atualizarLista();
        limparFormulario();
        app.mostrar(tela, "Gerente - Estoque");
    }

    private void atualizarCampos() {
        // Limpa apenas os componentes visuais, não os dados do armazém.
        especificos.getChildren().clear();
        if (tipo.getValue().equals("Eletrônico")) {
            Tela.campo(especificos, 0, "Voltagem", voltagem);
            Tela.campo(especificos, 1, "Garantia (meses)", garantia);
        } else {
            Tela.campo(especificos, 0, "Validade", validade);
            Tela.campo(especificos, 1, "Temperatura (°C)", temperatura);
            if (tipo.getValue().equals("Alimento")) {
                Tela.campo(especificos, 2, "Categoria", categoria);
                especificos.add(organico, 1, 3);
            } else {
                Tela.campo(especificos, 2, "Volume (ml)", volume);
                especificos.add(alcoolica, 1, 3);
            }
        }
    }

    private Produto lerFormulario() {
        String n = nome.getText();
        String d = descricao.getText();
        double pr = Tela.decimal(preco);
        double p = Tela.decimal(peso);
        int q = Tela.inteiro(quantidade);
        int m = Tela.inteiro(minimo);
        int t = Tela.inteiro(tempo);
        if (tipo.getValue().equals("Eletrônico")) {
            return new Eletronico(n, d, pr, p, q, m, t, voltagem.getValue(), Tela.inteiro(garantia));
        }
        LocalDate v = validade.getValue();
        double temp = Tela.decimal(temperatura);
        if (tipo.getValue().equals("Alimento")) {
            return new Alimento(n, d, pr, p, q, m, t, v, temp, categoria.getText(), organico.isSelected());
        }
        return new Bebida(n, d, pr, p, q, m, t, v, temp, Tela.inteiro(volume), alcoolica.isSelected());
    }

    private Produto selecionado() {
        Produto p = lista.getSelectionModel().getSelectedItem();
        if (p == null) {
            throw new IllegalArgumentException("Selecione um produto da lista.");
        }
        return p;
    }

    private void cadastrarProduto() {
        try {
            if (produtoEmEdicao != null) {
                throw new IllegalArgumentException("Clique em Novo / Limpar para cadastrar outro produto.");
            }
            Produto p = lerFormulario();
            estoque.adicionarProduto(p);
            atualizarLista();
            limparFormulario();
            Tela.sucesso("Produto cadastrado. Use Salvar alterações para gravar.");
        } catch (Exception erro) {
            Tela.erro(erro.getMessage());
        }
    }

    private void editarProduto() {
        try {
            if (produtoEmEdicao == null) {
                throw new IllegalArgumentException("Selecione um produto e clique em Carregar para editar.");
            }
            Produto novosDados = lerFormulario();
            estoque.atualizarProduto(produtoEmEdicao.getCodigo(), novosDados);
            atualizarLista();
            limparFormulario();
            Tela.sucesso("Produto atualizado.");
        } catch (Exception erro) {
            Tela.erro(erro.getMessage());
        }
    }

    private void removerProduto() {
        try {
            Produto p = selecionado();
            if (Tela.confirmar("Remover " + p.getNome() + "?")) {
                estoque.removerProduto(p.getCodigo());
                atualizarLista();
                limparFormulario();
                Tela.sucesso("Produto removido.");
            }
        } catch (Exception erro) {
            Tela.erro(erro.getMessage());
        }
    }

    private void reabastecerProduto() {
        try {
            Produto p = selecionado();
            int q = Tela.inteiro(quantidadeLote);
            if (p instanceof ProdutoPerecivel) {
                armazem.reabastecerProduto(p.getCodigo(), q, validadeLote.getValue());
            } else {
                armazem.reabastecerProduto(p.getCodigo(), q);
            }
            atualizarLista();
            limparFormulario();
            quantidadeLote.clear();
            Tela.sucesso("Estoque reabastecido.");
        } catch (Exception erro) {
            Tela.erro(erro.getMessage());
        }
    }

    private void verDetalhes() {
        try {
            Tela.sucesso(selecionado().exibirDetalhes());
        } catch (Exception erro) {
            Tela.erro(erro.getMessage());
        }
    }

    private void carregarProduto() {
        try {
            Produto p = selecionado();
            produtoEmEdicao = p;
            modo.setText("Editando produto " + p.getCodigo());
            tipo.setValue(p.getTipo());
            tipo.setDisable(true);
            atualizarCampos();
            nome.setText(p.getNome());
            descricao.setText(p.getDescricao());
            preco.setText(String.valueOf(p.getPrecoUnitario()));
            peso.setText(String.valueOf(p.getPeso()));
            quantidade.setText(String.valueOf(p.getQuantidadeEstoque()));
            minimo.setText(String.valueOf(p.getEstoqueMinimo()));
            tempo.setText(String.valueOf(p.getTempoSeparacao()));
            if (p instanceof ProdutoPerecivel) {
                ProdutoPerecivel perecivel = (ProdutoPerecivel) p;
                validade.setValue(perecivel.getDataValidade());
                temperatura.setText(String.valueOf(perecivel.getTemperaturaConservacao()));
            }
            if (p instanceof Alimento) {
                Alimento alimento = (Alimento) p;
                categoria.setText(alimento.getCategoria());
                organico.setSelected(alimento.isOrganico());
            } else if (p instanceof Bebida) {
                Bebida bebida = (Bebida) p;
                volume.setText(String.valueOf(bebida.getVolume()));
                alcoolica.setSelected(bebida.isAlcoolica());
            } else if (p instanceof Eletronico) {
                Eletronico eletronico = (Eletronico) p;
                voltagem.setValue(eletronico.getVoltagem());
                garantia.setText(String.valueOf(eletronico.getGarantia()));
            }
        } catch (Exception erro) {
            Tela.erro(erro.getMessage());
        }
    }

    private void limparFormulario() {
        produtoEmEdicao = null;
        modo.setText("Novo produto");
        tipo.setDisable(false);
        tipo.setValue("Alimento");
        nome.clear();
        descricao.clear();
        preco.clear();
        peso.clear();
        quantidade.clear();
        minimo.clear();
        tempo.clear();
        validade.setValue(LocalDate.now());
        temperatura.clear();
        categoria.clear();
        organico.setSelected(false);
        volume.clear();
        alcoolica.setSelected(false);
        voltagem.setValue(110);
        garantia.clear();
        atualizarCampos();
        lista.getSelectionModel().clearSelection();
    }

    private void atualizarLista() {
        lista.getItems().clear();
        alertas.getItems().clear();
        for (Produto p : armazem.getProdutos()) {
            lista.getItems().add(p);
            if (p.estaVencido()) {
                alertas.getItems().add("VENCIDO: " + p.getCodigo() + " - " + p.getNome());
            }
            if (p.estoqueBaixo()) {
                alertas.getItems().add("ESTOQUE BAIXO: " + p.getCodigo() + " - " + p.getNome());
            }
        }
        if (alertas.getItems().isEmpty()) {
            alertas.getItems().add("Nenhum alerta.");
        }
        capacidade.setText("Ocupado: " + String.format("%.2f", armazem.getPesoOcupado())
                + " kg | Capacidade: " + armazem.getCapacidadeMaxima() + " kg");
    }

    private void salvar() {
        try {
            app.salvar();
            Tela.sucesso("Alterações salvas!");
        } catch (Exception erro) {
            Tela.erro("Não foi possível salvar: " + erro.getMessage());
        }
    }

    private void sair() {
        try {
            app.salvar();
            app.mostrarLogin();
        } catch (Exception erro) {
            Tela.erro("Não foi possível salvar: " + erro.getMessage());
        }
    }
}
