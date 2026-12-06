package inf.fontoura.noticias.controller;

import inf.fontoura.noticias.Main;
import inf.fontoura.noticias.dao.CategoriaDAO;
import inf.fontoura.noticias.dao.NoticiaDAO;
import inf.fontoura.noticias.model.Categoria;
import inf.fontoura.noticias.model.Noticia;
import inf.fontoura.noticias.model.SituacaoNoticia;
import inf.fontoura.noticias.util.Sessao;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.time.LocalDateTime;

/** Cadastro, edição e exclusão de notícias (editor e administrador). */
public class NoticiasController {

    @FXML private TableView<Noticia> table;
    @FXML private TableColumn<Noticia, String> colTitulo;
    @FXML private TableColumn<Noticia, String> colCategoria;
    @FXML private TableColumn<Noticia, String> colSituacao;
    @FXML private TableColumn<Noticia, String> colDestaque;
    @FXML private TableColumn<Noticia, String> colData;

    @FXML private Label lblFormTitulo;
    @FXML private TextField txtTitulo;
    @FXML private TextArea txtResumo;
    @FXML private TextArea txtTexto;
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private ComboBox<SituacaoNoticia> cbSituacao;
    @FXML private CheckBox chkDestaque;
    @FXML private ImageView imgPreview;
    @FXML private Label lblImagem;

    private final NoticiaDAO noticiaDAO = new NoticiaDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final ObservableList<Noticia> dados = FXCollections.observableArrayList();

    private Noticia selecionada;  // null = nova notícia
    private String imagemCapa;

    @FXML
    private void initialize() {
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategoria().getNome()));
        colSituacao.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSituacao().toString()));
        colDestaque.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isDestaque() ? "Sim" : ""));
        colData.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDataFormatada()));
        table.setItems(dados);

        table.getSelectionModel().selectedItemProperty().addListener((obs, antiga, nova) -> {
            if (nova != null) preencherFormulario(nova);
        });

        cbSituacao.getItems().setAll(SituacaoNoticia.values());
        try {
            cbCategoria.getItems().setAll(categoriaDAO.listarAtivas());
        } catch (SQLException e) {
            showError("Erro ao carregar categorias:\n" + e.getMessage());
        }
        carregarTabela();
        onNovo();
    }

    private void carregarTabela() {
        try {
            dados.setAll(noticiaDAO.listar());
        } catch (SQLException e) {
            showError("Erro ao carregar notícias:\n" + e.getMessage());
        }
    }

    private void preencherFormulario(Noticia n) {
        selecionada = n;
        lblFormTitulo.setText("Editar notícia");
        txtTitulo.setText(n.getTitulo());
        txtResumo.setText(n.getResumo());
        txtTexto.setText(n.getTexto());
        cbCategoria.setValue(n.getCategoria());
        cbSituacao.setValue(n.getSituacao());
        chkDestaque.setSelected(n.isDestaque());
        mostrarImagem(n.getImagemCapa());
    }

    @FXML
    private void onNovo() {
        selecionada = null;
        table.getSelectionModel().clearSelection();
        lblFormTitulo.setText("Nova notícia");
        txtTitulo.clear();
        txtResumo.clear();
        txtTexto.clear();
        cbCategoria.setValue(null);
        cbSituacao.setValue(SituacaoNoticia.RASCUNHO);
        chkDestaque.setSelected(false);
        mostrarImagem(null);
    }

    @FXML
    private void onSalvar() {
        String titulo = txtTitulo.getText().trim();
        String resumo = txtResumo.getText().trim();
        String texto = txtTexto.getText().trim();

        // Validação
        if (titulo.isEmpty() || titulo.length() > 200) { showError("Informe o título (até 200 caracteres)."); return; }
        if (resumo.isEmpty() || resumo.length() > 300) { showError("Informe o resumo (até 300 caracteres)."); return; }
        if (texto.isEmpty()) { showError("Informe o texto da notícia."); return; }
        if (cbCategoria.getValue() == null) { showError("Escolha a categoria."); return; }

        Noticia n = (selecionada == null) ? new Noticia() : selecionada;
        n.setTitulo(titulo);
        n.setResumo(resumo);
        n.setTexto(texto);
        n.setCategoria(cbCategoria.getValue());
        n.setSituacao(cbSituacao.getValue());
        n.setDestaque(chkDestaque.isSelected());
        n.setImagemCapa(imagemCapa);

        if (n.getSituacao() == SituacaoNoticia.PUBLICADA && n.getDataPublicacao() == null) {
            n.setDataPublicacao(LocalDateTime.now());
        }

        try {
            if (n.getId() == null) {
                n.setAutor(Sessao.getUsuario());
                noticiaDAO.inserir(n);
            } else {
                noticiaDAO.atualizar(n);
            }
            showInfo("Notícia salva.");
            carregarTabela();
            onNovo();
        } catch (SQLException e) {
            showError("Erro ao salvar:\n" + e.getMessage());
        }
    }

    @FXML
    private void onExcluir() {
        Noticia n = table.getSelectionModel().getSelectedItem();
        if (n == null) {
            showError("Selecione uma notícia na tabela.");
            return;
        }
        Alert confirma = new Alert(Alert.AlertType.CONFIRMATION, "Excluir a notícia \"" + n.getTitulo() + "\"?");
        confirma.setHeaderText(null);
        if (confirma.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        try {
            noticiaDAO.excluir(n.getId());
            carregarTabela();
            onNovo();
        } catch (SQLException e) {
            showError("Erro ao excluir:\n" + e.getMessage());
        }
    }

    @FXML
    private void onEscolherImagem() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg"));
        File arquivo = chooser.showOpenDialog(Main.getJanela());
        if (arquivo == null) return;
        try {
            Files.createDirectories(Path.of("imagens"));
            String destino = "imagens/" + System.currentTimeMillis() + "_" + arquivo.getName();
            Files.copy(arquivo.toPath(), Path.of(destino), StandardCopyOption.REPLACE_EXISTING);
            mostrarImagem(destino);
        } catch (IOException e) {
            showError("Não foi possível copiar a imagem:\n" + e.getMessage());
        }
    }

    @FXML
    private void onRemoverImagem() {
        mostrarImagem(null);
    }

    private void mostrarImagem(String caminho) {
        imagemCapa = caminho;
        if (caminho != null && new File(caminho).exists()) {
            imgPreview.setImage(new Image(new File(caminho).toURI().toString()));
            lblImagem.setText(new File(caminho).getName());
        } else {
            imgPreview.setImage(null);
            lblImagem.setText("Nenhuma imagem");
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
