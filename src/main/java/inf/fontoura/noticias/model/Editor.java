package inf.fontoura.noticias.model;

/** Editor (equipe do museu) */
public class Editor extends Usuario {

    @Override
    public Perfil getPerfil() { return Perfil.EDITOR; }

    @Override
    public boolean podePublicarNoticias() { return true; }
}
