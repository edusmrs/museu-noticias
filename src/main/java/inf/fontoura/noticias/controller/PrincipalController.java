package inf.fontoura.noticias.controller;

import inf.fontoura.noticias.Main;
import inf.fontoura.noticias.model.Usuario;
import inf.fontoura.noticias.util.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

/**
 * Tela principal: menu à esquerda e conteúdo no centro.
 */
public class PrincipalController {

    @FXML private BorderPane painel;
    @FXML private Label lblUsuario;
    @FXML private Label lblPerfil;
    @FXML private Button btnFeed;
    @FXML private Button btnNoticias;
    @FXML private Button btnCategorias;
    @FXML private Button btnUsuarios;
    @FXML private Button btnPerfil;

    @FXML
    private void initialize() {
        Usuario usuario = Sessao.getUsuario();
        lblUsuario.setText(usuario.getNome());
        lblPerfil.setText(usuario.getPerfil().toString());

        mostrar(btnNoticias, usuario.podePublicarNoticias());
        mostrar(btnCategorias, usuario.podeGerenciarCategorias());
        mostrar(btnUsuarios, usuario.podeGerenciarUsuarios());

        Main.setAreaPrincipal(painel);
        onFeed();
    }

    @FXML private void onFeed() { abrir(btnFeed, "FeedView.fxml"); }
    @FXML private void onNoticias() { abrir(btnNoticias, "NoticiasView.fxml"); }
    @FXML private void onCategorias() { abrir(btnCategorias, "CategoriasView.fxml"); }
    @FXML private void onUsuarios() { abrir(btnUsuarios, "UsuariosView.fxml"); }
    @FXML private void onPerfil() { abrir(btnPerfil, "PerfilView.fxml"); }

    @FXML
    private void onSair() {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Deseja sair do sistema?");
        a.setHeaderText(null);
        if (a.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            Sessao.sair();
            Main.trocarTela("LoginView.fxml");
        }
    }

    private void abrir(Button botao, String fxml) {
        for (Button b : new Button[]{btnFeed, btnNoticias, btnCategorias, btnUsuarios, btnPerfil}) {
            b.getStyleClass().remove("ativo");
        }
        botao.getStyleClass().add("ativo");
        Main.abrirNoCentro(fxml);
    }

    private void mostrar(Button botao, boolean visivel) {
        botao.setVisible(visivel);
        botao.setManaged(visivel);
    }
}
