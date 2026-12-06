package inf.fontoura.noticias.controller;

import inf.fontoura.noticias.Main;
import inf.fontoura.noticias.model.Noticia;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;

/** Mostra a notícia completa. */
public class NoticiaDetalheController {

    @FXML private Label lblCategoria;
    @FXML private Label lblTitulo;
    @FXML private Label lblInfo;
    @FXML private Label lblResumo;
    @FXML private Label lblTexto;
    @FXML private ImageView imgCapa;

    public void mostrar(Noticia n) {
        lblCategoria.setText(n.getCategoria().getNome().toUpperCase());
        lblTitulo.setText(n.getTitulo());
        lblInfo.setText("Por " + n.getAutor().getNome() + "  •  " + n.getDataFormatada());
        lblResumo.setText(n.getResumo());
        lblTexto.setText(n.getTexto());

        if (n.getImagemCapa() != null && new File(n.getImagemCapa()).exists()) {
            imgCapa.setImage(new Image(new File(n.getImagemCapa()).toURI().toString()));
        } else {
            imgCapa.setManaged(false);
        }
    }

    @FXML
    private void onVoltar() {
        Main.abrirNoCentro("FeedView.fxml");
    }
}
