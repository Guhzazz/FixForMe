package br.fixforme.dados.dao;

import br.fixforme.dados.Conexao;
import br.fixforme.modelo.Denuncia;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Tabela Denuncia. */
public class DenunciaDAO {

    public void inserir(Denuncia d) throws SQLException {
        String sql = "INSERT INTO Denuncia (id, idAutor, idAlvo, motivo, detalhes, criadaEm) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, d.id);
            ps.setLong(2, d.autorId);
            ps.setLong(3, d.alvoId);
            ps.setString(4, d.motivo);
            ps.setString(5, d.detalhes);
            ps.setTimestamp(6, ServicoDAO.data(d.criadaEm));
            ps.executeUpdate();
        }
    }

    public void remover(long id) throws SQLException {
        String sql = "DELETE FROM Denuncia WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public List<Denuncia> listarTodos() throws SQLException {
        List<Denuncia> lista = new ArrayList<>();
        String sql = "SELECT * FROM Denuncia";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Denuncia d = new Denuncia();
                d.id = rs.getLong("id");
                d.autorId = rs.getLong("idAutor");
                d.alvoId = rs.getLong("idAlvo");
                d.motivo = rs.getString("motivo");
                d.detalhes = rs.getString("detalhes");
                d.criadaEm = ServicoDAO.data(rs.getTimestamp("criadaEm"));
                lista.add(d);
            }
        }
        return lista;
    }
}
