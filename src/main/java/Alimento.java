import java.time.LocalDate;

public class Alimento extends ProdutoPerecivel {
    private String categoria;
    private boolean organico;

    public Alimento() {
        this("Alimento", "", 1, 1, 0, 0, 1, LocalDate.now(), 0, "Geral", false);
    }

    public Alimento(String nome, String descricao, double preco, double peso, int estoque, int minimo,
                   int tempo, LocalDate validade, double temperatura, String categoria, boolean organico) {
        super(nome, descricao, preco, peso, estoque, minimo, tempo, validade, temperatura);
        setCategoria(categoria);
        setOrganico(organico);
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe a categoria.");
        }
        this.categoria = categoria.trim();
    }

    public boolean isOrganico() {
        return organico;
    }

    public void setOrganico(boolean organico) {
        this.organico = organico;
    }

    @Override
    public String getTipo() {
        return "Alimento";
    }

    @Override
    public double calcularTaxaManuseio() {
        return getPrecoUnitario() * 0.02;
    }

    @Override
    public String exibirDetalhes() {
        String resposta = "Não";
        if (organico) {
            resposta = "Sim";
        }
        return super.exibirDetalhes() + " | Categoria: " + categoria + " | Orgânico: " + resposta;
    }

    @Override
    void atualizarDados(Produto novo) {
        super.atualizarDados(novo);
        Alimento a = (Alimento) novo;
        setCategoria(a.getCategoria());
        setOrganico(a.isOrganico());
    }
}
