package Dao;

import Conexao.Conexao;
import Model.Conversa;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConversaDAO {

    public void inserir(Conversa c) throws SQLException {
        String sql = "INSERT INTO Conversa (idContratante, idPrestador) VALUES (?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, c.getIdContratante());
            ps.setInt(2, c.getIdPrestador());
            ps.executeUpdate();
        }
    }

    public void remover(int idContratante, int idPrestador) throws SQLException {
        String sql = "DELETE FROM Conversa WHERE idContratante=? AND idPrestador=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idContratante);
            ps.setInt(2, idPrestador);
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
                c.setIdContratante(rs.getInt("idContratante"));
                c.setIdPrestador(rs.getInt("idPrestador"));
                lista.add(c);
            }
        }
        return lista;
    }
}