package inf.fontoura.noticias.dao;

import inf.fontoura.noticias.db.Db;
import inf.fontoura.noticias.model.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {

    public void inserir(Categoria c) throws SQLException {
        final String sql = "INSERT INTO categoria (nome, ativo) VALUES (?, ?)";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNome());
            ps.setBoolean(2, c.isAtivo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) c.setId(rs.getInt(1));
            }
        }
    }

    public void atualizar(Categoria c) throws SQLException {
        final String sql = "UPDATE categoria SET nome=?, ativo=? WHERE id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNome());
            ps.setBoolean(2, c.isAtivo());
            ps.setInt(3, c.getId());
            ps.executeUpdate();
        }
    }

    public List<Categoria> listar() throws SQLException {
        return listar("SELECT * FROM categoria ORDER BY nome");
    }

    public List<Categoria> listarAtivas() throws SQLException {
        return listar("SELECT * FROM categoria WHERE ativo = TRUE ORDER BY nome");
    }

    public boolean nomeExiste(String nome, Integer idIgnorar) throws SQLException {
        final String sql = "SELECT COUNT(*) FROM categoria WHERE nome=? AND id<>?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nome);
            ps.setInt(2, idIgnorar == null ? 0 : idIgnorar);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private List<Categoria> listar(String sql) throws SQLException {
        List<Categoria> lista = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Categoria(rs.getInt("id"), rs.getString("nome"), rs.getBoolean("ativo")));
            }
        }
        return lista;
    }
}
