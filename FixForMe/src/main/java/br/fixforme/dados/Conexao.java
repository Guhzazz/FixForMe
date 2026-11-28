package br.fixforme.dados;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Abre conexões com o MySQL. Cada pessoa do grupo pode usar a sua senha sem mexer no código:
 * defina as variáveis de ambiente FIXFORME_DB_URL, FIXFORME_DB_USUARIO e FIXFORME_DB_SENHA
 * (no IntelliJ: Run > Edit Configurations > Environment variables). Sem elas valem os padrões abaixo.
 * O banco "fixforme" é criado sozinho se não existir (createDatabaseIfNotExist).
 */
public class Conexao {

    private static final String URL = env("FIXFORME_DB_URL",
            "jdbc:mysql://localhost:3306/fixforme?createDatabaseIfNotExist=true&serverTimezone=America/Sao_Paulo");
    private static final String USER = env("FIXFORME_DB_USUARIO", "root");
    private static final String PASSWORD = env("FIXFORME_DB_SENHA", "nova_senha");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String env(String nome, String padrao) {
        String v = System.getenv(nome);
        return v == null || v.isBlank() ? padrao : v;
    }
}
