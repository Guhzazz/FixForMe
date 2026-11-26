package com.mycompany.hum.jdbc;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class FabricaConexao {

    private static String url;
    private static String usuario;
    private static String senha;

    public static void main(String[] args) {
        String sql = "SELECT COUNT(*) AS total FROM DEBOR.SETOR";
        try (java.sql.Connection conn = getConexao();
             java.sql.PreparedStatement stmt = conn.prepareStatement(sql);
             java.sql.ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                System.out.println("CONEXÃO OK! Total de setores cadastrados no DB2: " + rs.getInt("total"));
            }
        } catch (Exception e) {
            System.err.println("ERRO NA CONEXÃO COM O DB2:");
            e.printStackTrace();
        }
    }

    static {
        try {
            InputStream input = FabricaConexao.class.getClassLoader().getResourceAsStream("db.properties");
            Properties prop = new Properties();

            if (input != null) {
                prop.load(input);
                url = prop.getProperty("db.url");
                usuario = prop.getProperty("db.usuario");
                senha = prop.getProperty("db.senha");
            } else {
                url = System.getenv().getOrDefault("DB_URL", "jdbc:db2://localhost:50000/MAVENDB");
                usuario = System.getenv().getOrDefault("DB_USER", "db2inst1");
                senha = System.getenv().getOrDefault("DB_PASS", "Sebomultimania789!");
            }

            Class.forName("com.ibm.db2.jcc.DB2Driver");
        } catch (Exception e) {
            throw new ExceptionInInitializerError("Erro ao inicializar as configurações de conexão com o banco: " + e.getMessage());
        }
    }

    public static Connection getConexao() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }
}