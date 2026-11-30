import java.time.LocalDate;

public class Bebida extends ProdutoPerecivel implements Fragil {
    private int volume;
    private boolean alcoolica;

    public Bebida() {
        this("Bebida", "", 1, 1, 0, 0, 1, LocalDate.now(), 0, 1, false);
    }

    public Bebida(String nome, String descricao, double preco, double peso, int estoque, int minimo,
                  int tempo, LocalDate validade, double temperatura, int volume, boolean alcoolica) {
        super(nome, descricao, preco, peso, estoque, minimo, tempo, validade, temperatura);
        setVolume(volume);
        setAlcoolica(alcoolica);
    }

    public int getVolume() {
        return volume;
    }

    public void setVolume(int volume) {
        if (volume <= 0) {
            throw new IllegalArgumentException("Volume deve ser maior que zero.");
        }
        this.volume = volume;
    }

    public boolean isAlcoolica() {
        return alcoolica;
    }

    public void setAlcoolica(boolean alcoolica) {
        this.alcoolica = alcoolica;
    }

    @Override
    public String getTipo() {
        return "Bebida";
    }

    @Override
    public double calcularTaxaManuseio() {
        return getPrecoUnitario() * 0.03;
    }

    @Override
    public double getTaxaEmbalagemEspecial() {
        return 4.0;
    }

    @Override
    public String getInstrucoesManuseio() {
        return "Transportar na vertical e evitar impactos.";
    }

    @Override
    public String exibirDetalhes() {
        String resposta = "Não";
        if (alcoolica) {
            resposta = "Sim";
        }
        return super.exibirDetalhes() + " | " + volume + " ml | Alcoólica: " + resposta + " | " + getInstrucoesManuseio();
    }

    @Override
    void atualizarDados(Produto novo) {
        super.atualizarDados(novo);
        Bebida b = (Bebida) novo;
        setVolume(b.getVolume());
        setAlcoolica(b.isAlcoolica());
    }
}
