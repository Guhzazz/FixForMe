package br.fixforme.dados.dao;

import br.fixforme.dados.Conexao;
import br.fixforme.modelo.Usuario;
import java.sql.*;
import java.util.List;

/** Tabela Certificado: os arquivos que o prestador mostra no perfil (u.certificados). */
public class CertificadoDAO {

    public void inserir(long idPrestador, String descricao) throws SQLException {
        String sql = "INSERT INTO Certificado (idPrestador, descricao) VALUES (?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idPrestador);
            ps.setString(2, descricao);
            ps.executeUpdate();
        }
    }

    public void remover(int id) throws SQLException {
        String sql = "DELETE FROM Certificado WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void carregarEm(List<Usuario> usuarios) throws SQLException {
        String sql = "SELECT * FROM Certificado ORDER BY id";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                long id = rs.getLong("idPrestador");
                usuarios.stream().filter(u -> u.id == id).findFirst().orElseThrow().certificados.add(rs.getString("descricao"));
            }
        }
    }
}
