import java.io.Serializable;

public class Endereco implements Serializable {
    private String rua;
    private String numero;
    private String cidade;

    public Endereco() {
        this("Rua não informada", "S/N", "Cidade não informada");
    }

    public Endereco(String rua, String numero, String cidade) {
        setRua(rua);
        setNumero(numero);
        setCidade(cidade);
    }

    public String getRua() {
        return rua;
    }

    public void setRua(String rua) {
        if (rua == null || rua.trim().length() < 3) {
            throw new IllegalArgumentException("Rua: mínimo de 3 caracteres.");
        }
        this.rua = rua.trim();
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        if (numero == null || numero.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o número.");
        }
        this.numero = numero.trim();
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        if (cidade == null || cidade.trim().length() < 3) {
            throw new IllegalArgumentException("Cidade: mínimo de 3 caracteres.");
        }
        this.cidade = cidade.trim();
    }

    @Override
    public String toString() {
        return rua + ", " + numero + " - " + cidade;
    }
}
