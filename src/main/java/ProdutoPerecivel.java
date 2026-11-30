import java.time.LocalDate;

public abstract class ProdutoPerecivel extends Produto {
    private LocalDate dataValidade;
    private double temperaturaConservacao;

    public ProdutoPerecivel() {
        this("Perecível", "", 1, 1, 0, 0, 1, LocalDate.now(), 0);
    }

    public ProdutoPerecivel(String nome, String descricao, double preco, double peso, int estoque,
                            int minimo, int tempo, LocalDate validade, double temperatura) {
        super(nome, descricao, preco, peso, estoque, minimo, tempo);
        setDataValidade(validade);
        setTemperaturaConservacao(temperatura);
    }

    public LocalDate getDataValidade() {
        return dataValidade;
    }

    public void setDataValidade(LocalDate dataValidade) {
        if (dataValidade == null || dataValidade.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Validade não pode estar no passado.");
        }
        this.dataValidade = dataValidade;
    }

    public double getTemperaturaConservacao() {
        return temperaturaConservacao;
    }

    public void setTemperaturaConservacao(double temperaturaConservacao) {
        if (!Double.isFinite(temperaturaConservacao)) {
            throw new IllegalArgumentException("Temperatura inválida.");
        }
        this.temperaturaConservacao = temperaturaConservacao;
    }

    @Override
    public boolean estaVencido() {
        return dataValidade.isBefore(LocalDate.now());
    }
    // Sobrecarga: além da quantidade, recebe a validade do novo lote.
    public void reabastecer(int quantidade, LocalDate novaValidade) {
        if (novaValidade == null || novaValidade.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Validade do lote inválida.");
        }
        // O modelo tem uma validade por produto. Mantém a mais próxima enquanto há estoque antigo.
        if (getQuantidadeEstoque() > 0 && estaVencido()) {
            throw new IllegalArgumentException("Retire o estoque vencido antes de reabastecer.");
        }
        LocalDate validade = dataValidade;
        if (getQuantidadeEstoque() == 0 || novaValidade.isBefore(dataValidade)) {
            validade = novaValidade;
        }
        super.reabastecer(quantidade);
        setDataValidade(validade);
    }

    @Override
    void atualizarDados(Produto novo) {
        ProdutoPerecivel p = (ProdutoPerecivel) novo;
        super.atualizarDados(novo);
        setDataValidade(p.getDataValidade());
        setTemperaturaConservacao(p.getTemperaturaConservacao());
    }

    @Override
    public String exibirDetalhes() {
        return super.detalhesBasicos() + " | Validade: " + dataValidade + " | " + temperaturaConservacao + " °C";
    }
}
