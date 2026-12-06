package inf.fontoura.noticias.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centraliza a conexão com o MySQL.
 */
public class Db {

    private static final String ARQUIVO = "db.properties";

    private static String url;
    private static String usuario;
    private static String senha;

    private Db() {
    }

    public static Connection getConnection() throws SQLException {
        carregarConfiguracao();
        return DriverManager.getConnection(url, usuario, senha);
    }

    private static synchronized void carregarConfiguracao() throws SQLException {
        if (url != null) {
            return;
        }
        Path caminho = Path.of(ARQUIVO);
        if (!Files.exists(caminho)) {
            throw new SQLException("Arquivo db.properties não encontrado na pasta do projeto ("
                    + caminho.toAbsolutePath() + ").\n"
                    + "Copie o db.properties.example para db.properties e ajuste usuário e senha.");
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(caminho)) {
            props.load(in);
        } catch (IOException e) {
            throw new SQLException("Erro ao ler o db.properties: " + e.getMessage(), e);
        }
        url = props.getProperty("db.url");
        usuario = props.getProperty("db.usuario");
        senha = props.getProperty("db.senha", "");
        if (url == null || usuario == null) {
            throw new SQLException("O db.properties precisa ter as chaves db.url e db.usuario.");
        }
    }
}
