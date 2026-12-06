package inf.fontoura.noticias.util;

import inf.fontoura.noticias.model.Usuario;

/** Guarda o usuário que fez login. */
public class Sessao {

    private static Usuario usuarioLogado;

    public static Usuario getUsuario() { return usuarioLogado; }

    public static void setUsuario(Usuario usuario) { usuarioLogado = usuario; }

    public static void sair() { usuarioLogado = null; }
}
