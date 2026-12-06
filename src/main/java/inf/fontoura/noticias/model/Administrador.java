package inf.fontoura.noticias.model;

/** Administrador */
public class Administrador extends Usuario {

    @Override
    public Perfil getPerfil() { return Perfil.ADMIN; }

    @Override
    public boolean podePublicarNoticias() { return true; }

    @Override
    public boolean podeGerenciarCategorias() { return true; }

    @Override
    public boolean podeGerenciarUsuarios() { return true; }
}
