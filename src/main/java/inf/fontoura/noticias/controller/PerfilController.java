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

/** "Meu perfil": o usuário altera os próprios dados e a senha. */
public class PerfilController {

    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private Label lblPerfil;
    @FXML private PasswordField txtSenhaAtual;
    @FXML private PasswordField txtNovaSenha;
    @FXML private PasswordField txtConfirmar;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void initialize() {
        Usuario u = Sessao.getUsuario();
        txtNome.setText(u.getNome());
        txtEmail.setText(u.getEmail());
        lblPerfil.setText(u.getPerfil().toString());
    }

    @FXML
    private void onSalvarDados() {
        Usuario u = Sessao.getUsuario();
        String nome = txtNome.getText().trim();
        String email = txtEmail.getText().trim().toLowerCase();

        if (nome.isEmpty()) { showError("Informe o nome."); return; }
        if (!email.contains("@") || !email.contains(".")) { showError("Informe um e-mail válido."); return; }

        try {
            if (usuarioDAO.emailExiste(email, u.getId())) {
                showError("Este e-mail já está cadastrado.");
                return;
            }
            u.setNome(nome);
            u.setEmail(email);
            usuarioDAO.atualizar(u);
            showInfo("Dados atualizados.");
            Main.trocarTela("PrincipalView.fxml"); // recarrega para atualizar o nome no menu
        } catch (SQLException e) {
            showError("Erro ao salvar:\n" + e.getMessage());
        }
    }

    @FXML
    private void onAlterarSenha() {
        Usuario u = Sessao.getUsuario();
        String nova = txtNovaSenha.getText();

        if (!SenhaUtil.verificar(txtSenhaAtual.getText(), u.getSenhaHash())) { showError("A senha atual está incorreta."); return; }
        if (nova.length() < 6) { showError("A nova senha precisa ter pelo menos 6 caracteres."); return; }
        if (!nova.equals(txtConfirmar.getText())) { showError("A confirmação não confere com a nova senha."); return; }

        try {
            String hash = SenhaUtil.gerarHash(nova);
            usuarioDAO.atualizarSenha(u.getId(), hash);
            u.setSenhaHash(hash);
            txtSenhaAtual.clear();
            txtNovaSenha.clear();
            txtConfirmar.clear();
            showInfo("Senha alterada.");
        } catch (SQLException e) {
            showError("Erro ao salvar:\n" + e.getMessage());
        }
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
