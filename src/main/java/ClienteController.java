import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

public class ClienteController {
    private App app;
    private Cliente cliente;
    private Pedido pedido;
    private ComboBox<Armazem> armazens = new ComboBox<Armazem>();
    private ListView<Produto> produtos = new ListView<Produto>();
    private ListView<ItemPedido> itens = new ListView<ItemPedido>();
    private TextField quantidade = new TextField("1");
    private Label total = new Label("Total: R$ 0,00");
    private Label tempo = new Label("Espera: 0 min");
    private Label atual = new Label("Nenhum armazém aberto");

    public ClienteController(App app, Cliente cliente) {
        this.app = app;
        this.cliente = cliente;
    }

    public void mostrar() {
        for (Armazem armazem : app.getDados().getArmazens()) {
            armazens.getItems().add(armazem);
        }
        if (armazens.getItems().isEmpty()) {
            atual.setText("Nenhum armazém cadastrado. Entre como gerente e cadastre um.");
        }
        armazens.setPromptText("Selecione um armazém");
        Button abrir = new Button("Abrir armazém");
        Button adicionar = new Button("Adicionar ao pedido");
        Button remover = new Button("Remover item");
        Button finalizar = new Button("Finalizar pedido");
        Button detalhes = new Button("Ver detalhes do produto");
        Button historico = new Button("Histórico");
        Button sair = new Button("Salvar e sair");
        abrir.setOnAction(e -> abrirArmazem());
        adicionar.setOnAction(e -> adicionarItem());
        remover.setOnAction(e -> removerItem());
        finalizar.setOnAction(e -> finalizarPedido());
        detalhes.setOnAction(e -> verDetalhes());
        historico.setOnAction(e -> mostrarHistorico());
        sair.setOnAction(e -> sair());

        produtos.setPrefSize(510, 420);
        itens.setPrefSize(510, 420);
        quantidade.setPrefWidth(70);
        VBox esquerda = new VBox(8, new Label("Produtos disponíveis"), produtos, detalhes,
                new HBox(8, new Label("Quantidade"), quantidade, adicionar));
        VBox direita = new VBox(8, new Label("Seu pedido"), itens, remover, total, tempo, finalizar);
        VBox tela = Tela.coluna();
        tela.getChildren().addAll(new Label("Cliente: " + cliente.getNome()),
                new HBox(8, armazens, abrir, historico, sair), atual, new HBox(12, esquerda, direita));
        app.mostrar(tela, "Cliente - Pedidos");
    }

    private void abrirArmazem() {
        try {
            Armazem armazem = armazens.getValue();
            if (armazem == null) {
                throw new IllegalArgumentException("Selecione um armazém cadastrado.");
            }
            pedido = app.getDados().abrirPedido(cliente, armazem);
            atual.setText("Armazém aberto: " + armazem.getNome());
            atualizarTela();
            app.salvar();
        } catch (Exception erro) {
            Tela.erro(erro.getMessage());
        }
    }

    private void verificarPedido() {
        if (pedido == null) {
            throw new IllegalArgumentException("Abra um armazém primeiro.");
        }
    }

    private void adicionarItem() {
        try {
            verificarPedido();
            Produto produto = produtos.getSelectionModel().getSelectedItem();
            int qtd = Tela.inteiro(quantidade);
            pedido.adicionarItem(produto, qtd);
            atualizarTela();
            app.salvar();
        } catch (Exception erro) {
            Tela.erro(erro.getMessage());
        }
    }

    private void removerItem() {
        try {
            verificarPedido();
            ItemPedido item = itens.getSelectionModel().getSelectedItem();
            pedido.removerItem(item);
            atualizarTela();
            app.salvar();
        } catch (Exception erro) {
            Tela.erro(erro.getMessage());
        }
    }

    private void finalizarPedido() {
        try {
            verificarPedido();
            if (!Tela.confirmar("Deseja finalizar o pedido?")) {
                return;
            }
            app.getDados().finalizarPedido(pedido);
            String mensagem = "Pedido finalizado!\nTotal: R$ " + String.format("%.2f", pedido.calcularTotal())
                    + "\nEspera: " + pedido.calcularTempoEspera() + " min";
            Armazem armazem = pedido.getArmazem();
            pedido = app.getDados().abrirPedido(cliente, armazem);
            atualizarTela();
            app.salvar();
            Tela.sucesso(mensagem);
        } catch (Exception erro) {
            Tela.erro(erro.getMessage());
        }
    }

    private void atualizarTela() {
        produtos.getItems().clear();
        for (Produto produto : pedido.getArmazem().getProdutosDisponiveis()) {
            produtos.getItems().add(produto);
        }
        itens.getItems().clear();
        for (ItemPedido item : pedido.getItens()) {
            itens.getItems().add(item);
        }
        total.setText("Total: R$ " + String.format("%.2f", pedido.calcularTotal()));
        tempo.setText("Espera: " + pedido.calcularTempoEspera() + " min");
    }

    private void verDetalhes() {
        Produto produto = produtos.getSelectionModel().getSelectedItem();
        if (produto == null) {
            Tela.erro("Selecione um produto.");
        } else {
            Tela.sucesso(produto.exibirDetalhes());
        }
    }

    private void mostrarHistorico() {
        String texto = "";
        for (Pedido p : app.getDados().getPedidos()) {
            if (p.getCliente() == cliente && p.getStatus().equals("FINALIZADO")) {
                texto = texto + p.getArmazem().getNome() + " | R$ " + String.format("%.2f", p.calcularTotal())
                        + " | " + p.calcularTempoEspera() + " min\n";
                for (ItemPedido item : p.getItens()) {
                    texto = texto + item + "\n";
                }
                texto = texto + "\n";
            }
        }
        if (texto.isEmpty()) {
            texto = "Nenhum pedido finalizado.";
        }
        Tela.sucesso(texto);
    }

    private void sair() {
        try {
            app.salvar();
            app.mostrarLogin();
        } catch (Exception erro) {
            Tela.erro(erro.getMessage());
        }
    }
}
