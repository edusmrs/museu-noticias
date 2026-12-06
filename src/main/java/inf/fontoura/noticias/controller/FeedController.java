package inf.fontoura.noticias.controller;

import inf.fontoura.noticias.Main;
import inf.fontoura.noticias.dao.CategoriaDAO;
import inf.fontoura.noticias.dao.NoticiaDAO;
import inf.fontoura.noticias.model.Categoria;
import inf.fontoura.noticias.model.Noticia;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.File;
import java.sql.SQLException;
import java.util.List;

/** Feed: notícias publicadas, com filtro por categoria e busca. */
public class FeedController {

    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private TextField txtBusca;
    @FXML private VBox listaNoticias;
    @FXML private Label lblTotal;

    private final NoticiaDAO noticiaDAO = new NoticiaDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    private final Categoria todas = new Categoria(null, "Todas as categorias", true);

    @FXML
    private void initialize() {
        cbCategoria.getItems().add(todas);
        try {
            cbCategoria.getItems().addAll(categoriaDAO.listarAtivas());
        } catch (SQLException e) {
            showError(e.getMessage());
        }
        cbCategoria.setValue(todas);
        carregar();
    }

    @FXML
    private void onBuscar() {
        carregar();
    }

    @FXML
    private void onLimpar() {
        txtBusca.clear();
        cbCategoria.setValue(todas);
        carregar();
    }

    private void carregar() {
        listaNoticias.getChildren().clear();
        try {
            List<Noticia> noticias = noticiaDAO.listarFeed(cbCategoria.getValue().getId(), txtBusca.getText());
            lblTotal.setText(noticias.size() + " notícia(s)");
            if (noticias.isEmpty()) {
                listaNoticias.getChildren().add(new Label("Nenhuma notícia encontrada."));
            }
            for (Noticia n : noticias) {
                listaNoticias.getChildren().add(criarCard(n));
            }
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private HBox criarCard(Noticia n) {
        ImageView imagem = new ImageView();
        imagem.setFitWidth(180);
        imagem.setFitHeight(110);
        imagem.setPreserveRatio(true);
        if (n.getImagemCapa() != null && new File(n.getImagemCapa()).exists()) {
            imagem.setImage(new Image(new File(n.getImagemCapa()).toURI().toString()));
        }

        Label info = new Label(n.getCategoria().getNome().toUpperCase() + "  •  " + n.getDataFormatada());
        info.getStyleClass().add("card-info");
        Label titulo = new Label(n.getTitulo());
        titulo.getStyleClass().add("card-titulo");
        titulo.setWrapText(true);
        Label resumo = new Label(n.getResumo());
        resumo.setWrapText(true);

        VBox textos = new VBox(6, info, titulo, resumo);
        if (n.isDestaque()) {
            Label selo = new Label("Destaque");
            selo.getStyleClass().add("selo");
            textos.getChildren().add(0, selo);
        }
        HBox.setHgrow(textos, Priority.ALWAYS);

        HBox card = new HBox(16, imagem, textos);
        card.getStyleClass().add("card");
        if (n.isDestaque()) card.getStyleClass().add("card-destaque");
        card.setCursor(Cursor.HAND);
        card.setOnMouseClicked(e -> abrirNoticia(n));
        return card;
    }

    private void abrirNoticia(Noticia n) {
        NoticiaDetalheController detalhe = Main.abrirNoCentro("NoticiaDetalheView.fxml");
        detalhe.mostrar(n);
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, "Erro ao acessar o banco de dados:\n" + msg);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
