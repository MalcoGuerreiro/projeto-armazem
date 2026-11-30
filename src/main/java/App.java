import java.io.IOException;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;

public class App extends Application {
    private Stage janela;
    private DadosSistema dados;
    private String arquivo = "dados-v2.ser";

    @Override
    public void start(Stage stage) {
        janela = stage;
        try {
            dados = ArquivoDados.carregar(arquivo);
        } catch (Exception erro) {
            Tela.erro("Não foi possível carregar os dados. O arquivo foi preservado.\n" + erro.getMessage());
            return;
        }
        mostrarLogin();
        janela.show();
    }

    public DadosSistema getDados() {
        return dados;
    }

    public void salvar() throws IOException {
        ArquivoDados.salvar(dados, arquivo);
    }

    public void mostrar(VBox tela, String titulo) {
        janela.setTitle(titulo);
        ScrollPane rolagem = new ScrollPane(tela);
        rolagem.setFitToWidth(true);
        janela.setScene(new Scene(rolagem, 1120, 740));
    }

    public void mostrarLogin() {
        LoginController controller = new LoginController(this);
        controller.mostrarLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
