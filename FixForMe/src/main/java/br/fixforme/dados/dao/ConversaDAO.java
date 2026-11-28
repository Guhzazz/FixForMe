package br.fixforme.dados.dao;

import br.fixforme.dados.Conexao;
import br.fixforme.modelo.Conversa;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Tabela Conversa: uma por par (contratante, prestador). */
public class ConversaDAO {

    public void inserir(Conversa c) throws SQLException {
        String sql = "INSERT INTO Conversa (id, idContratante, idPrestador) VALUES (?, ?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, c.id);
            ps.setLong(2, c.contratanteId);
            ps.setLong(3, c.prestadorId);
            ps.executeUpdate();
        }
    }

    public void remover(long id) throws SQLException {
        String sql = "DELETE FROM Conversa WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public List<Conversa> listarTodos() throws SQLException {
        List<Conversa> lista = new ArrayList<>();
        String sql = "SELECT * FROM Conversa";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Conversa c = new Conversa();
                c.id = rs.getLong("id");
                c.contratanteId = rs.getLong("idContratante");
                c.prestadorId = rs.getLong("idPrestador");
                lista.add(c);
            }
        }
        return lista;
    }
}
