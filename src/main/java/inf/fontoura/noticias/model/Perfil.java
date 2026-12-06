package inf.fontoura.noticias.model;

/** Perfis de acesso do sistema. */
public enum Perfil {
    ADMIN("Administrador"),
    EDITOR("Editor"),
    LEITOR("Leitor");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
