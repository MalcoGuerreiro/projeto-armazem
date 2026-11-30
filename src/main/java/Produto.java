import java.io.Serializable;

public abstract class Produto implements Serializable {
    private int codigo;
    private String nome;
    private String descricao;
    private double precoUnitario;
    private double peso;
    private int quantidadeEstoque;
    private int estoqueMinimo;
    private int tempoSeparacao;

    public Produto() {
        this("Produto", "", 1, 1, 0, 0, 1);
    }

    public Produto(String nome, String descricao, double precoUnitario, double peso,
                   int quantidadeEstoque, int estoqueMinimo, int tempoSeparacao) {
        setNome(nome);
        setDescricao(descricao);
        setPrecoUnitario(precoUnitario);
        setPeso(peso);
        setQuantidadeEstoque(quantidadeEstoque);
        setEstoqueMinimo(estoqueMinimo);
        setTempoSeparacao(tempoSeparacao);
    }

    public int getCodigo() {
        return codigo;
    }
    // Apenas o modelo do armazém atribui o código ao cadastrar.
    void atribuirCodigo(int codigo) {
        if (codigo <= 0 || this.codigo != 0) {
            throw new IllegalArgumentException("Código inválido ou já atribuído.");
        }
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < 3) {
            throw new IllegalArgumentException("Nome: mínimo de 3 caracteres.");
        }
        this.nome = nome.trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        if (descricao == null) {
            throw new IllegalArgumentException("Descrição inválida.");
        }
        this.descricao = descricao;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(double precoUnitario) {
        if (!Double.isFinite(precoUnitario) || precoUnitario <= 0) {
            throw new IllegalArgumentException("Preço deve ser maior que zero.");
        }
        this.precoUnitario = precoUnitario;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (!Double.isFinite(peso) || peso <= 0) {
            throw new IllegalArgumentException("Peso deve ser maior que zero.");
        }
        this.peso = peso;
    }

    public int getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public void setQuantidadeEstoque(int quantidadeEstoque) {
        if (quantidadeEstoque < 0) {
            throw new IllegalArgumentException("Estoque não pode ser negativo.");
        }
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(int estoqueMinimo) {
        if (estoqueMinimo < 0) {
            throw new IllegalArgumentException("Estoque mínimo não pode ser negativo.");
        }
        this.estoqueMinimo = estoqueMinimo;
    }

    public int getTempoSeparacao() {
        return tempoSeparacao;
    }

    public void setTempoSeparacao(int tempoSeparacao) {
        if (tempoSeparacao <= 0) {
            throw new IllegalArgumentException("Tempo de separação deve ser maior que zero.");
        }
        this.tempoSeparacao = tempoSeparacao;
    }

    public double getPesoTotal() {
        return peso * quantidadeEstoque;
    }

    public boolean estoqueBaixo() {
        return quantidadeEstoque <= estoqueMinimo;
    }

    public boolean estaVencido() {
        return false;
    }

    public void reabastecer(int quantidade) {
        if (quantidade <= 0 || quantidade > Integer.MAX_VALUE - quantidadeEstoque) {
            throw new IllegalArgumentException("Quantidade de reabastecimento inválida.");
        }
        setQuantidadeEstoque(quantidadeEstoque + quantidade);
    }

    public void retirarEstoque(int quantidade) {
        if (quantidade <= 0 || quantidade > quantidadeEstoque) {
            throw new IllegalArgumentException("Estoque insuficiente: " + nome);
        }
        setQuantidadeEstoque(quantidadeEstoque - quantidade);
    }
    // Usado após a validação de capacidade e tipo feita pelo Armazem.
    void atualizarDados(Produto novo) {
        setNome(novo.getNome());
        setDescricao(novo.getDescricao());
        setPrecoUnitario(novo.getPrecoUnitario());
        setPeso(novo.getPeso());
        setQuantidadeEstoque(novo.getQuantidadeEstoque());
        setEstoqueMinimo(novo.getEstoqueMinimo());
        setTempoSeparacao(novo.getTempoSeparacao());
    }

    public String detalhesBasicos() {
        return codigo + " - " + nome + " | " + descricao + " | R$ " + String.format("%.2f", precoUnitario)
            + " | " + peso + " kg/un. | Estoque: " + quantidadeEstoque + " | Mín.: " + estoqueMinimo
            + " | " + tempoSeparacao + " min/un.";
    }

    public abstract String getTipo();
    public abstract double calcularTaxaManuseio();
    public abstract String exibirDetalhes();
    @Override
    public String toString() {
        return codigo + " - " + nome + " (" + getTipo() + ") | R$ " + String.format("%.2f", precoUnitario)
                + " | Estoque: " + quantidadeEstoque;
    }
}
