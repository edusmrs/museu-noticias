package inf.fontoura.noticias.model;

/** Leitor (comunidade e pesquisadores): */
public class Leitor extends Usuario {

    @Override
    public Perfil getPerfil() { return Perfil.LEITOR; }
}
