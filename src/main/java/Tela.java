import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.scene.Node;

// Pequenos métodos de interface usados em mais de uma tela.
public class Tela {
    public static VBox coluna() {
        VBox coluna = new VBox(8);
        coluna.setPadding(new Insets(12));
        return coluna;
    }

    public static GridPane grade() {
        GridPane grade = new GridPane();
        grade.setHgap(8);
        grade.setVgap(6);
        return grade;
    }

    public static void campo(GridPane grade, int linha, String texto, Node campo) {
        grade.add(new Label(texto), 0, linha);
        grade.add(campo, 1, linha);
    }

    public static int inteiro(TextField campo) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("Informe um número inteiro válido.");
        }
    }

    public static double decimal(TextField campo) {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("Informe um número decimal válido.");
        }
    }

    public static void erro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText("Não foi possível realizar a operação");
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    public static void sucesso(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    public static boolean confirmar(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setContentText(mensagem);
        return alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
