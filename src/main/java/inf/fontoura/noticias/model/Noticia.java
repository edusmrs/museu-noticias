package inf.fontoura.noticias.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Noticia {

    private Integer id;
    private String titulo;
    private String resumo;
    private String texto;
    private String imagemCapa;
    private Categoria categoria;
    private Usuario autor;
    private SituacaoNoticia situacao = SituacaoNoticia.RASCUNHO;
    private boolean destaque;
    private LocalDateTime dataPublicacao;

    public Noticia() {}

    public String getDataFormatada() {
        if (dataPublicacao == null) return "-";
        return dataPublicacao.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getResumo() { return resumo; }
    public void setResumo(String resumo) { this.resumo = resumo; }

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }

    public String getImagemCapa() { return imagemCapa; }
    public void setImagemCapa(String imagemCapa) { this.imagemCapa = imagemCapa; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public Usuario getAutor() { return autor; }
    public void setAutor(Usuario autor) { this.autor = autor; }

    public SituacaoNoticia getSituacao() { return situacao; }
    public void setSituacao(SituacaoNoticia situacao) { this.situacao = situacao; }

    public boolean isDestaque() { return destaque; }
    public void setDestaque(boolean destaque) { this.destaque = destaque; }

    public LocalDateTime getDataPublicacao() { return dataPublicacao; }
    public void setDataPublicacao(LocalDateTime dataPublicacao) { this.dataPublicacao = dataPublicacao; }

    @Override
    public String toString() { return titulo; }
}
