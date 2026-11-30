import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

public class LoginController {
    private App app;
    private TextField email = new TextField();
    private PasswordField senha = new PasswordField();
    private TextField nome = new TextField();
    private ComboBox<String> perfil = new ComboBox<String>();

    public LoginController(App app) {
        this.app = app;
    }

    public void mostrarLogin() {
        // Cria campos novos para esta tela.
        email = new TextField();
        senha = new PasswordField();
        VBox tela = Tela.coluna();
        GridPane grade = Tela.grade();
        Tela.campo(grade, 0, "E-mail", email);
        Tela.campo(grade, 1, "Senha", senha);
        Button entrar = new Button("Entrar");
        Button cadastrar = new Button("Cadastrar usuário");
        entrar.setOnAction(e -> entrar());
        cadastrar.setOnAction(e -> mostrarCadastro());
        tela.getChildren().addAll(new Label("Sistema de Armazém - Login"), grade,
                new HBox(8, entrar, cadastrar));
        app.mostrar(tela, "Login");
    }

    private void entrar() {
        try {
            Usuario usuario = app.getDados().autenticar(email.getText(), senha.getText());
            if (usuario instanceof GerenteArmazem) {
                GerenteArmazem gerente = (GerenteArmazem) usuario;
                GerenteController controller = new GerenteController(app, gerente);
                controller.mostrar();
            } else if (usuario instanceof Cliente) {
                Cliente cliente = (Cliente) usuario;
                ClienteController controller = new ClienteController(app, cliente);
                controller.mostrar();
            }
        } catch (Exception erro) {
            Tela.erro(erro.getMessage());
        }
    }

    private void mostrarCadastro() {
        nome = new TextField();
        email = new TextField();
        senha = new PasswordField();
        perfil = new ComboBox<String>();
        perfil.getItems().add("Cliente");
        perfil.getItems().add("Gerente");
        perfil.setValue("Cliente");
        GridPane grade = Tela.grade();
        Tela.campo(grade, 0, "Nome", nome);
        Tela.campo(grade, 1, "E-mail", email);
        Tela.campo(grade, 2, "Senha", senha);
        Tela.campo(grade, 3, "Perfil", perfil);
        Button salvar = new Button("Cadastrar");
        Button voltar = new Button("Voltar");
        salvar.setOnAction(e -> cadastrar());
        voltar.setOnAction(e -> mostrarLogin());
        VBox tela = Tela.coluna();
        tela.getChildren().addAll(new Label("Cadastro de usuário"), grade, new HBox(8, salvar, voltar));
        app.mostrar(tela, "Cadastro");
    }

    private void cadastrar() {
        try {
            Usuario usuario;
            if (perfil.getValue().equals("Gerente")) {
                usuario = new GerenteArmazem(nome.getText(), email.getText(), senha.getText());
            } else {
                usuario = new Cliente(nome.getText(), email.getText(), senha.getText());
            }
            app.getDados().cadastrarUsuario(usuario);
            app.salvar();
            Tela.sucesso("Usuário cadastrado!");
            mostrarLogin();
        } catch (Exception erro) {
            Tela.erro(erro.getMessage());
        }
    }
}
