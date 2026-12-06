package inf.fontoura.noticias.model;

/** Situação da notícia. */
public enum SituacaoNoticia {
    RASCUNHO("Rascunho"),
    PUBLICADA("Publicada"),
    ARQUIVADA("Arquivada");

    private final String descricao;

    SituacaoNoticia(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
