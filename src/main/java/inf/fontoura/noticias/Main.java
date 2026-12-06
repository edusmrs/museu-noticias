package inf.fontoura.noticias;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Classe principal: abre a janela e cuida da troca de telas.
 * - trocarTela(): troca a tela inteira (Login, Cadastro, Principal)
 * - abrirNoCentro(): troca só o conteúdo do meio da tela Principal (Feed, Notícias...)
 */

public class Main extends Application {

    private static Stage janela;
    private static BorderPane areaPrincipal;

    @Override
    public void start(Stage stage) throws IOException {
        janela = stage;
        Scene scene = new Scene(carregar("LoginView.fxml").load(), 1100, 700);
        scene.getStylesheets().add(Objects.requireNonNull(Main.class.getResource("css/style.css")).toExternalForm());
        stage.setTitle("Museu Treze de Maio - Notícias");
        stage.setScene(scene);
        stage.show();
    }

    public static void trocarTela(String fxml) {
        try {
            Parent root = carregar(fxml).load();
            janela.getScene().setRoot(root);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao abrir " + fxml, e);
        }
    }

    public static void setAreaPrincipal(BorderPane painel) {
        areaPrincipal = painel;
    }

    public static <T> T abrirNoCentro(String fxml) {
        try {
            FXMLLoader loader = carregar(fxml);
            areaPrincipal.setCenter(loader.load());
            return loader.getController();
        } catch (IOException e) {
            throw new RuntimeException("Erro ao abrir " + fxml, e);
        }
    }

    public static Stage getJanela() {
        return janela;
    }

    private static FXMLLoader carregar(String fxml) {
        return new FXMLLoader(Main.class.getResource("view/" + fxml));
    }

    public static void main(String[] args) {
        launch();
    }
}
