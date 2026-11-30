public class Eletronico extends Produto implements Fragil {
    private int voltagem;
    private int garantia;

    public Eletronico() {
        this("Eletrônico", "", 1, 1, 0, 0, 1, 110, 0);
    }

    public Eletronico(String nome, String descricao, double preco, double peso, int estoque, int minimo,
                      int tempo, int voltagem, int garantia) {
        super(nome, descricao, preco, peso, estoque, minimo, tempo);
        setVoltagem(voltagem);
        setGarantia(garantia);
    }

    public int getVoltagem() {
        return voltagem;
    }

    public void setVoltagem(int voltagem) {
        if (voltagem != 110 && voltagem != 220) {
            throw new IllegalArgumentException("Voltagem deve ser 110 ou 220.");
        }
        this.voltagem = voltagem;
    }

    public int getGarantia() {
        return garantia;
    }

    public void setGarantia(int garantia) {
        if (garantia < 0 || garantia > 60) {
            throw new IllegalArgumentException("Garantia deve estar entre 0 e 60 meses.");
        }
        this.garantia = garantia;
    }

    @Override
    public String getTipo() {
        return "Eletrônico";
    }

    @Override
    public double calcularTaxaManuseio() {
        return getPrecoUnitario() * 0.05;
    }

    @Override
    public double getTaxaEmbalagemEspecial() {
        return 4.0;
    }

    @Override
    public String getInstrucoesManuseio() {
        return "Proteger contra impactos e umidade.";
    }

    @Override
    public String exibirDetalhes() {
        return super.detalhesBasicos() + " | " + voltagem + " V | Garantia: " + garantia + " meses | " + getInstrucoesManuseio();
    }

    @Override
    void atualizarDados(Produto novo) {
        super.atualizarDados(novo);
        Eletronico e = (Eletronico) novo;
        setVoltagem(e.getVoltagem());
        setGarantia(e.getGarantia());
    }
}
