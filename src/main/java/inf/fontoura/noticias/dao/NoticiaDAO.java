package inf.fontoura.noticias.dao;

import inf.fontoura.noticias.db.Db;
import inf.fontoura.noticias.model.Categoria;
import inf.fontoura.noticias.model.Noticia;
import inf.fontoura.noticias.model.Perfil;
import inf.fontoura.noticias.model.SituacaoNoticia;
import inf.fontoura.noticias.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class NoticiaDAO {

    private static final String SELECT =
            "SELECT n.*, c.nome AS categoria_nome, u.nome AS autor_nome, u.perfil AS autor_perfil "
            + "FROM noticia n "
            + "JOIN categoria c ON c.id = n.categoria_id "
            + "JOIN usuario u ON u.id = n.autor_id ";

    public void inserir(Noticia n) throws SQLException {
        final String sql = "INSERT INTO noticia (titulo, resumo, texto, imagem_capa, categoria_id, situacao, "
                + "destaque, data_publicacao, autor_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, n);
            ps.setInt(9, n.getAutor().getId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) n.setId(rs.getInt(1));
            }
        }
    }

    public void atualizar(Noticia n) throws SQLException {
        final String sql = "UPDATE noticia SET titulo=?, resumo=?, texto=?, imagem_capa=?, categoria_id=?, "
                + "situacao=?, destaque=?, data_publicacao=? WHERE id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            preencher(ps, n);
            ps.setInt(9, n.getId());
            ps.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        final String sql = "DELETE FROM noticia WHERE id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Noticia> listar() throws SQLException {
        List<Noticia> lista = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + "ORDER BY n.id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        }
        return lista;
    }

    /**
     * Feed: só notícias publicadas, destaques primeiro, depois da mais recente para a mais antiga.
     * categoriaId = null -> todas as categorias. busca vazia -> sem busca.
     */
    public List<Noticia> listarFeed(Integer categoriaId, String busca) throws SQLException {
        final String sql = SELECT
                + "WHERE n.situacao = 'PUBLICADA' "
                + "AND (? IS NULL OR n.categoria_id = ?) "
                + "AND (n.titulo LIKE ? OR n.resumo LIKE ? OR n.texto LIKE ?) "
                + "ORDER BY n.destaque DESC, n.data_publicacao DESC";
        String termo = "%" + (busca == null ? "" : busca.trim()) + "%";

        List<Noticia> lista = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, categoriaId);
            ps.setObject(2, categoriaId);
            ps.setString(3, termo);
            ps.setString(4, termo);
            ps.setString(5, termo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(map(rs));
            }
        }
        return lista;
    }

    /** Os 8 primeiros parâmetros são iguais no INSERT e no UPDATE. */
    private void preencher(PreparedStatement ps, Noticia n) throws SQLException {
        ps.setString(1, n.getTitulo());
        ps.setString(2, n.getResumo());
        ps.setString(3, n.getTexto());
        ps.setString(4, n.getImagemCapa());
        ps.setInt(5, n.getCategoria().getId());
        ps.setString(6, n.getSituacao().name());
        ps.setBoolean(7, n.isDestaque());
        ps.setTimestamp(8, n.getDataPublicacao() == null ? null : Timestamp.valueOf(n.getDataPublicacao()));
    }

    private Noticia map(ResultSet rs) throws SQLException {
        Noticia n = new Noticia();
        n.setId(rs.getInt("id"));
        n.setTitulo(rs.getString("titulo"));
        n.setResumo(rs.getString("resumo"));
        n.setTexto(rs.getString("texto"));
        n.setImagemCapa(rs.getString("imagem_capa"));
        n.setSituacao(SituacaoNoticia.valueOf(rs.getString("situacao")));
        n.setDestaque(rs.getBoolean("destaque"));
        Timestamp data = rs.getTimestamp("data_publicacao");
        if (data != null) n.setDataPublicacao(data.toLocalDateTime());

        n.setCategoria(new Categoria(rs.getInt("categoria_id"), rs.getString("categoria_nome"), true));

        Usuario autor = Usuario.criar(Perfil.valueOf(rs.getString("autor_perfil")));
        autor.setId(rs.getInt("autor_id"));
        autor.setNome(rs.getString("autor_nome"));
        n.setAutor(autor);
        return n;
    }
}
