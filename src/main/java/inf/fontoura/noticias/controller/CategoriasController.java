package inf.fontoura.noticias.controller;

import inf.fontoura.noticias.dao.CategoriaDAO;
import inf.fontoura.noticias.model.Categoria;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;

/** Cadastro de categorias (administrador). Em vez de excluir, a categoria é desativada. */
public class CategoriasController {

    @FXML private TableView<Categoria> table;
    @FXML private TableColumn<Categoria, String> colNome;
    @FXML private TableColumn<Categoria, String> colSituacao;
    @FXML private Label lblFormTitulo;
    @FXML private TextField txtNome;
    @FXML private CheckBox chkAtiva;

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final ObservableList<Categoria> dados = FXCollections.observableArrayList();
    private Categoria selecionada;

    @FXML
    private void initialize() {
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colSituacao.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAtivo() ? "Ativa" : "Inativa"));
        table.setItems(dados);

        table.getSelectionModel().selectedItemProperty().addListener((obs, antiga, nova) -> {
            if (nova != null) {
                selecionada = nova;
                lblFormTitulo.setText("Editar categoria");
                txtNome.setText(nova.getNome());
                chkAtiva.setSelected(nova.isAtivo());
            }
        });
        carregarTabela();
        onNovo();
    }

    private void carregarTabela() {
        try {
            dados.setAll(categoriaDAO.listar());
        } catch (SQLException e) {
            showError("Erro ao carregar categorias:\n" + e.getMessage());
        }
    }

    @FXML
    private void onNovo() {
        selecionada = null;
        table.getSelectionModel().clearSelection();
        lblFormTitulo.setText("Nova categoria");
        txtNome.clear();
        chkAtiva.setSelected(true);
    }

    @FXML
    private void onSalvar() {
        String nome = txtNome.getText().trim();
        if (nome.isEmpty() || nome.length() > 60) {
            showError("Informe o nome da categoria (até 60 caracteres).");
            return;
        }
        Integer id = (selecionada == null) ? null : selecionada.getId();
        try {
            if (categoriaDAO.nomeExiste(nome, id)) {
                showError("Já existe uma categoria com esse nome.");
                return;
            }
            Categoria c = new Categoria(id, nome, chkAtiva.isSelected());
            if (id == null) {
                categoriaDAO.inserir(c);
            } else {
                categoriaDAO.atualizar(c);
            }
            carregarTabela();
            onNovo();
        } catch (SQLException e) {
            showError("Erro ao salvar:\n" + e.getMessage());
        }
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
