package inf.fontoura.noticias.controller;

import inf.fontoura.noticias.dao.UsuarioDAO;
import inf.fontoura.noticias.model.Perfil;
import inf.fontoura.noticias.model.Usuario;
import inf.fontoura.noticias.util.SenhaUtil;
import inf.fontoura.noticias.util.Sessao;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;

/** Gerenciamento de usuários (administrador): cadastrar, mudar perfil e ativar/desativar. */
public class UsuariosController {

    @FXML private TableView<Usuario> table;
    @FXML private TableColumn<Usuario, String> colNome;
    @FXML private TableColumn<Usuario, String> colEmail;
    @FXML private TableColumn<Usuario, String> colPerfil;
    @FXML private TableColumn<Usuario, String> colSituacao;

    @FXML private Label lblFormTitulo;
    @FXML private Label lblDicaSenha;
    @FXML private TextField txtNome;
    @FXML private TextField txtEmail;
    @FXML private ComboBox<Perfil> cbPerfil;
    @FXML private CheckBox chkAtivo;
    @FXML private PasswordField txtSenha;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final ObservableList<Usuario> dados = FXCollections.observableArrayList();
    private Usuario selecionado;

    @FXML
    private void initialize() {
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colPerfil.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPerfil().toString()));
        colSituacao.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAtivo() ? "Ativo" : "Inativo"));
        table.setItems(dados);

        cbPerfil.getItems().setAll(Perfil.values());
        table.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) preencherFormulario(novo);
        });
        carregarTabela();
        onNovo();
    }

    private void carregarTabela() {
        try {
            dados.setAll(usuarioDAO.listar());
        } catch (SQLException e) {
            showError("Erro ao carregar usuários:\n" + e.getMessage());
        }
    }

    private void preencherFormulario(Usuario u) {
        selecionado = u;
        lblFormTitulo.setText("Editar usuário");
        lblDicaSenha.setText("Deixe em branco para manter a senha atual.");
        txtNome.setText(u.getNome());
        txtEmail.setText(u.getEmail());
        cbPerfil.setValue(u.getPerfil());
        chkAtivo.setSelected(u.isAtivo());
        txtSenha.clear();
    }

    @FXML
    private void onNovo() {
        selecionado = null;
        table.getSelectionModel().clearSelection();
        lblFormTitulo.setText("Novo usuário");
        lblDicaSenha.setText("Mínimo de 6 caracteres.");
        txtNome.clear();
        txtEmail.clear();
        cbPerfil.setValue(Perfil.EDITOR);
        chkAtivo.setSelected(true);
        txtSenha.clear();
    }

    @FXML
    private void onSalvar() {
        String nome = txtNome.getText().trim();
        String email = txtEmail.getText().trim().toLowerCase();
        String senha = txtSenha.getText();
        boolean novo = (selecionado == null);

        if (nome.isEmpty()) { showError("Informe o nome."); return; }
        if (!email.contains("@") || !email.contains(".")) { showError("Informe um e-mail válido."); return; }
        if (cbPerfil.getValue() == null) { showError("Escolha o perfil."); return; }
        if ((novo || !senha.isEmpty()) && senha.length() < 6) { showError("A senha precisa ter pelo menos 6 caracteres."); return; }

        // O administrador não pode se desativar nem tirar o próprio perfil de administrador
        if (!novo && selecionado.getId().equals(Sessao.getUsuario().getId())
                && (!chkAtivo.isSelected() || cbPerfil.getValue() != Perfil.ADMIN)) {
            showError("Você não pode desativar nem mudar o perfil do seu próprio usuário.");
            return;
        }

        try {
            Integer id = novo ? null : selecionado.getId();
            if (usuarioDAO.emailExiste(email, id)) {
                showError("Este e-mail já está cadastrado.");
                return;
            }
            Usuario u = Usuario.criar(cbPerfil.getValue());
            u.setId(id);
            u.setNome(nome);
            u.setEmail(email);
            u.setAtivo(chkAtivo.isSelected());

            if (novo) {
                u.setSenhaHash(SenhaUtil.gerarHash(senha));
                usuarioDAO.inserir(u);
            } else {
                usuarioDAO.atualizar(u);
                if (!senha.isEmpty()) {
                    usuarioDAO.atualizarSenha(id, SenhaUtil.gerarHash(senha));
                }
            }
            showInfo("Usuário salvo.");
            carregarTabela();
            onNovo();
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
