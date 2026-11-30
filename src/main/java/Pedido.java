import java.io.Serializable;
import java.util.ArrayList;

public class Pedido implements Serializable {
    private Cliente cliente;
    private Armazem armazem;
    private ArrayList<ItemPedido> itens = new ArrayList<ItemPedido>();
    private String status = "ABERTO";

    public Pedido(Cliente cliente, Armazem armazem) {
        if (cliente == null || armazem == null) {
            throw new IllegalArgumentException("Cliente e armazém obrigatórios.");
        }
        this.cliente = cliente;
        this.armazem = armazem;
    }

    public Pedido(Cliente cliente, Armazem armazem, Produto produto, int quantidade) {
        this(cliente, armazem);
        adicionarItem(produto, quantidade);
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Armazem getArmazem() {
        return armazem;
    }

    public String getStatus() {
        return status;
    }

    public ArrayList<ItemPedido> getItens() {
        return new ArrayList<ItemPedido>(itens);
    }
    private void verificarAberto() {
        if (!status.equals("ABERTO")) {
            throw new IllegalArgumentException("Pedido já finalizado.");
        }
    }

    public static double calcularTaxaEmbalagem(Produto produto) {
        if (produto instanceof Fragil) {
            Fragil fragil = (Fragil) produto;
            return fragil.getTaxaEmbalagemEspecial();
        }
        return 0;
    }
    private void verificarProduto(Produto produto, long quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("Selecione um produto.");
        }
        if (armazem.buscarProduto(produto.getCodigo()) != produto || produto.estaVencido() || quantidade <= 0 || quantidade > produto.getQuantidadeEstoque()) {
            throw new IllegalArgumentException("Produto indisponível ou estoque insuficiente: " + produto.getNome());
        }
    }

    public void adicionarItem(Produto produto, int quantidade) {
        verificarAberto();
        verificarProduto(produto, quantidade);
        for (ItemPedido item : itens) {
            if (item.getProduto() == produto) {
                long soma = (long) item.getQuantidade() + quantidade;
                verificarProduto(produto, soma);
                item.setQuantidade((int) soma);
                return;
            }
        }
        // Composição: Pedido cria o ItemPedido.
        itens.add(new ItemPedido(produto, quantidade));
    }

    public void removerItem(ItemPedido item) {
        verificarAberto();
        if (!itens.remove(item)) {
            throw new IllegalArgumentException("Selecione um item do pedido.");
        }
    }

    public double calcularTotal() {
        double total = 0;
        for (ItemPedido item : itens) {
            total = total + item.calcularValor();
        }
        return total;
    }

    public long calcularTempoEspera() {
        long tempo = 0;
        for (ItemPedido item : itens) {
            tempo = tempo + item.calcularTempo();
        }
        return tempo;
    }

    public void finalizar() {
        verificarAberto();
        if (itens.isEmpty()) {
            throw new IllegalArgumentException("O pedido está vazio.");
        }
        // Primeiro verifica TODOS os itens. Nenhum estoque muda se algum falhar.
        for (ItemPedido item : itens) {
            verificarProduto(item.getProduto(), item.getQuantidade());
        }
        for (ItemPedido item : itens) {
            item.congelar();
            item.getProduto().retirarEstoque(item.getQuantidade());
        }
        status = "FINALIZADO";
    }
}
