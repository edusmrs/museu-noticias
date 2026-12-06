package inf.fontoura.noticias.controller;

import inf.fontoura.noticias.Main;
import inf.fontoura.noticias.dao.UsuarioDAO;
import inf.fontoura.noticias.model.Usuario;
import inf.fontoura.noticias.util.SenhaUtil;
import inf.fontoura.noticias.util.Sessao;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class LoginController {

    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;
    @FXML private Label lblErro;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void onEntrar() {
        String email = txtEmail.getText().trim().toLowerCase();
        String senha = txtSenha.getText();

        if (email.isEmpty() || senha.isEmpty()) {
            lblErro.setText("Informe e-mail e senha.");
            return;
        }
        try {
            Usuario usuario = usuarioDAO.buscarPorEmail(email);
            if (usuario == null || !SenhaUtil.verificar(senha, usuario.getSenhaHash())) {
                lblErro.setText("E-mail ou senha inválidos.");
                return;
            }
            if (!usuario.isAtivo()) {
                lblErro.setText("Usuário desativado. Procure o administrador.");
                return;
            }
            Sessao.setUsuario(usuario);
            Main.trocarTela("PrincipalView.fxml");
        } catch (SQLException e) {
            showError("Erro ao acessar o banco de dados:\n" + e.getMessage());
        }
    }

    @FXML
    private void onCriarConta() {
        Main.trocarTela("CadastroView.fxml");
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
