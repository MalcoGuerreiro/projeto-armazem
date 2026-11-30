import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;

// Toda a leitura e gravação fica nesta classe.
public class ArquivoDados {
    public static void salvar(DadosSistema dados, String nomeArquivo) throws IOException {
        // O try fecha o arquivo automaticamente, mesmo quando ocorre um erro.
        try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(nomeArquivo))) {
            saida.writeObject(dados);
        }
    }

    public static DadosSistema carregar(String nomeArquivo) throws IOException, ClassNotFoundException {
        File arquivo = new File(nomeArquivo);
        if (!arquivo.exists()) {
            return new DadosSistema();
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(arquivo))) {
            return (DadosSistema) entrada.readObject();
        }
    }
}
