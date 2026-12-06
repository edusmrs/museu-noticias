package inf.fontoura.noticias.controller;

import inf.fontoura.noticias.Main;
import inf.fontoura.noticias.dao.UsuarioDAO;
import inf.fontoura.noticias.model.Leitor;
import inf.fontoura.noticias.model.Usuario;
import inf.fontoura.noticias.util.SenhaUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;

/** Tela "Criar conta": quem se cadastra por aqui entra como Leitor. */
public class CadastroController {

    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;
    @FXML private PasswordField txtConfirmar;
    @FXML private Label lblErro;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void onCadastrar() {
        String nome = txtNome.getText().trim();
        String email = txtEmail.getText().trim().toLowerCase();
        String senha = txtSenha.getText();

        if (nome.isEmpty()) { lblErro.setText("Informe o nome."); return; }
        if (!email.contains("@") || !email.contains(".")) { lblErro.setText("Informe um e-mail válido."); return; }
        if (senha.length() < 6) { lblErro.setText("A senha precisa ter pelo menos 6 caracteres."); return; }
        if (!senha.equals(txtConfirmar.getText())) { lblErro.setText("A confirmação não confere com a senha."); return; }

        try {
            if (usuarioDAO.emailExiste(email, null)) {
                lblErro.setText("Este e-mail já está cadastrado.");
                return;
            }
            Usuario u = new Leitor();
            u.setNome(nome);
            u.setEmail(email);
            u.setSenhaHash(SenhaUtil.gerarHash(senha));
            usuarioDAO.inserir(u);

            showInfo("Conta criada! Agora é só entrar com seu e-mail e senha.");
            Main.trocarTela("LoginView.fxml");
        } catch (SQLException e) {
            showError("Erro ao salvar:\n" + e.getMessage());
        }
    }

    @FXML
    private void onVoltar() {
        Main.trocarTela("LoginView.fxml");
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
