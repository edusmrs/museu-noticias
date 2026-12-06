package inf.fontoura.noticias.model;

/**
 * Usuário do sistema. É abstrata: todo usuário é um Administrador, Editor ou Leitor.
 */
public abstract class Usuario {

    private Integer id;
    private String nome;
    private String email;
    private String senhaHash;
    private boolean ativo = true;

    public Usuario() {}

    public abstract Perfil getPerfil();

    public boolean podePublicarNoticias() { return false; }
    public boolean podeGerenciarCategorias() { return false; }
    public boolean podeGerenciarUsuarios() { return false; }

    public static Usuario criar(Perfil perfil) {
        if (perfil == Perfil.ADMIN) return new Administrador();
        if (perfil == Perfil.EDITOR) return new Editor();
        return new Leitor();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    @Override
    public String toString() { return nome; }
}
