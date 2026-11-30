import java.io.Serializable;

public class ItemPedido implements Serializable {
    private Produto produto;
    private int quantidade;
    private boolean congelado;
    private String nomeFinal;
    private double valorFinal;
    private long tempoFinal;

    public ItemPedido(Produto produto) {
        this(produto, 1);
    }

    public ItemPedido(Produto produto, int quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto inválido.");
        }
        this.produto = produto;
        setQuantidade(quantidade);
    }

    public Produto getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }
    void setQuantidade(int quantidade) {
        if (congelado || quantidade <= 0 || quantidade > produto.getQuantidadeEstoque()) {
            throw new IllegalArgumentException("Quantidade inválida ou estoque insuficiente: " + produto.getNome());
        }
        this.quantidade = quantidade;
    }

    public double calcularValor() {
        if (congelado) {
            return valorFinal;
        }
        return (produto.getPrecoUnitario() + produto.calcularTaxaManuseio() + Pedido.calcularTaxaEmbalagem(produto)) * quantidade;
    }

    public long calcularTempo() {
        if (congelado) {
            return tempoFinal;
        }
        return (long) produto.getTempoSeparacao() * quantidade;
    }
    // Guarda os valores históricos antes de reduzir o estoque.
    void congelar() {
        nomeFinal = produto.getNome();
        valorFinal = calcularValor();
        tempoFinal = calcularTempo();
        congelado = true;
    }

    @Override
    public String toString() {
        String nome = produto.getNome();
        if (congelado) {
            nome = nomeFinal;
        }
        return nome + " x " + quantidade + " | R$ " + String.format("%.2f", calcularValor());
    }
}
