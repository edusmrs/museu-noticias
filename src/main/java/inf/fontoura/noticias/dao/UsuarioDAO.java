package inf.fontoura.noticias.dao;

import inf.fontoura.noticias.db.Db;
import inf.fontoura.noticias.model.Perfil;
import inf.fontoura.noticias.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public void inserir(Usuario u) throws SQLException {
        final String sql = "INSERT INTO usuario (nome, email, senha_hash, perfil, ativo) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getSenhaHash());
            ps.setString(4, u.getPerfil().name());
            ps.setBoolean(5, u.isAtivo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) u.setId(rs.getInt(1));
            }
        }
    }

    /** Atualiza nome, e-mail, perfil e situação (a senha tem um método próprio). */
    public void atualizar(Usuario u) throws SQLException {
        final String sql = "UPDATE usuario SET nome=?, email=?, perfil=?, ativo=? WHERE id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPerfil().name());
            ps.setBoolean(4, u.isAtivo());
            ps.setInt(5, u.getId());
            ps.executeUpdate();
        }
    }

    public void atualizarSenha(int id, String senhaHash) throws SQLException {
        final String sql = "UPDATE usuario SET senha_hash=? WHERE id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, senhaHash);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /** Usado no login. Retorna null se não encontrar. */
    public Usuario buscarPorEmail(String email) throws SQLException {
        final String sql = "SELECT * FROM usuario WHERE email=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<Usuario> listar() throws SQLException {
        final String sql = "SELECT * FROM usuario ORDER BY nome";
        List<Usuario> lista = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        }
        return lista;
    }

    /** Verifica se o e-mail já é de outro usuário (idIgnorar = o próprio usuário, ou null se for novo). */
    public boolean emailExiste(String email, Integer idIgnorar) throws SQLException {
        final String sql = "SELECT COUNT(*) FROM usuario WHERE email=? AND id<>?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, idIgnorar == null ? 0 : idIgnorar);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /** Transforma uma linha do ResultSet em um objeto do perfil certo. */
    private Usuario map(ResultSet rs) throws SQLException {
        Usuario u = Usuario.criar(Perfil.valueOf(rs.getString("perfil")));
        u.setId(rs.getInt("id"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setSenhaHash(rs.getString("senha_hash"));
        u.setAtivo(rs.getBoolean("ativo"));
        return u;
    }
}
