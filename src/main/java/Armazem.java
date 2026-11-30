import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

public class Armazem implements GerenciavelEstoque, Serializable {
    private String nome;
    private Endereco endereco;
    private double capacidadeMaxima;
    private ArrayList<Produto> produtos = new ArrayList<Produto>();
    private int proximoCodigo = 1;

    public Armazem() {
        this("Armazém", "Rua não informada", "S/N", "Cidade não informada", 1);
    }

    public Armazem(String nome, String rua, String numero, String cidade, double capacidadeMaxima) {
        setNome(nome);
        setEndereco(rua, numero, cidade);
        setCapacidadeMaxima(capacidadeMaxima);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < 3) {
            throw new IllegalArgumentException("Nome do armazém: mínimo de 3 caracteres.");
        }
        this.nome = nome.trim();
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(String rua, String numero, String cidade) {
        // Composição: o próprio Armazem cria seu Endereco.
        this.endereco = new Endereco(rua, numero, cidade);
    }

    public double getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public void setCapacidadeMaxima(double capacidadeMaxima) {
        if (!Double.isFinite(capacidadeMaxima) || capacidadeMaxima <= 0 || capacidadeMaxima < getPesoOcupado()) {
            throw new IllegalArgumentException("Capacidade deve ser positiva e não inferior ao peso ocupado.");
        }
        this.capacidadeMaxima = capacidadeMaxima;
    }

    public ArrayList<Produto> getProdutos() {
        return new ArrayList<Produto>(produtos);
    }

    public double getPesoOcupado() {
        double total = 0;
        for (Produto p : produtos) {
            total = total + p.getPesoTotal();
        }
        return total;
    }

    public double getEspacoDisponivel() {
        return capacidadeMaxima - getPesoOcupado();
    }
    private void verificarCapacidade(double pesoNovo) {
        if (!Double.isFinite(pesoNovo) || pesoNovo > capacidadeMaxima + 0.000000001) {
            throw new IllegalArgumentException("Capacidade excedida. Espaço disponível: " + String.format("%.2f", getEspacoDisponivel()) + " kg.");
        }
    }

    @Override
    public void adicionarProduto(Produto produto) {
        if (produto == null || produto.getCodigo() != 0) {
            throw new IllegalArgumentException("Produto inválido ou já cadastrado.");
        }
        if (produto.estaVencido()) {
            throw new IllegalArgumentException("Produto vencido.");
        }
        verificarCapacidade(getPesoOcupado() + produto.getPesoTotal());
        produto.atribuirCodigo(proximoCodigo);
        proximoCodigo++;
        produtos.add(produto);
    }

    @Override
    public Produto buscarProduto(int codigo) {
        for (Produto p : produtos) {
            if (p.getCodigo() == codigo) {
                return p;
            }
        }
        return null;
    }
    private Produto exigirProduto(int codigo) {
        Produto p = buscarProduto(codigo);
        if (p == null) {
            throw new IllegalArgumentException("Produto não encontrado.");
        }
        return p;
    }

    @Override
    public void atualizarProduto(int codigo, Produto novosDados) {
        Produto antigo = exigirProduto(codigo);
        if (novosDados == null || !antigo.getTipo().equals(novosDados.getTipo())) {
            throw new IllegalArgumentException("Não é possível mudar o tipo de produto.");
        }
        if (novosDados.estaVencido()) {
            throw new IllegalArgumentException("Informe uma validade atual ou futura.");
        }
        verificarCapacidade(getPesoOcupado() - antigo.getPesoTotal() + novosDados.getPesoTotal());
        antigo.atualizarDados(novosDados);
    }

    @Override
    public void removerProduto(int codigo) {
        produtos.remove(exigirProduto(codigo));
    }

    public void reabastecerProduto(int codigo, int quantidade) {
        Produto p = exigirProduto(codigo);
        if (p instanceof ProdutoPerecivel) {
            throw new IllegalArgumentException("Informe a validade do lote perecível.");
        }
        verificarReabastecimento(p, quantidade);
        p.reabastecer(quantidade);
    }

    public void reabastecerProduto(int codigo, int quantidade, LocalDate validade) {
        Produto p = exigirProduto(codigo);
        if (!(p instanceof ProdutoPerecivel)) {
            throw new IllegalArgumentException("Esse produto não tem validade.");
        }
        verificarReabastecimento(p, quantidade);
        ProdutoPerecivel perecivel = (ProdutoPerecivel) p;
        perecivel.reabastecer(quantidade, validade);
    }
    private void verificarReabastecimento(Produto p, int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }
        verificarCapacidade(getPesoOcupado() + p.getPeso() * quantidade);
    }

    public ArrayList<Produto> getProdutosDisponiveis() {
        ArrayList<Produto> disponiveis = new ArrayList<Produto>();
        for (Produto p : produtos) {
            if (!p.estaVencido() && p.getQuantidadeEstoque() > 0) {
                disponiveis.add(p);
            }
        }
        return disponiveis;
    }

    @Override
    public String toString() {
        return nome + " - " + endereco;
    }
}
