package Dao;

import Conexao.Conexao;
import Model.Servico;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServicoDAO {

    public void inserir(Servico s) throws SQLException {
        String sql = "INSERT INTO Servico (idContratante, idPrestador, local, descricao, notaContratante, notaPrestados, avaliacaoContratante, avaliacaoPrestador) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getIdContratante());
            ps.setInt(2, s.getIdPrestador());
            ps.setInt(3, s.getLocal());
            ps.setString(4, s.getDescricao());
            ps.setFloat(5, s.getNotaContratante());
            ps.setFloat(6, s.getNotaPrestados());
            ps.setString(7, s.getAvaliacaoContratante());
            ps.setString(8, s.getAvaliacaoPrestador());
            ps.executeUpdate();
        }
    }

    public void alterar(Servico s) throws SQLException {
        String sql = "UPDATE Servico SET local=?, descricao=?, notaContratante=?, notaPrestados=?, avaliacaoContratante=?, avaliacaoPrestador=? WHERE idContratante=? AND idPrestador=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getLocal());
            ps.setString(2, s.getDescricao());
            ps.setFloat(3, s.getNotaContratante());
            ps.setFloat(4, s.getNotaPrestados());
            ps.setString(5, s.getAvaliacaoContratante());
            ps.setString(6, s.getAvaliacaoPrestador());
            ps.setInt(7, s.getIdContratante());
            ps.setInt(8, s.getIdPrestador());
            ps.executeUpdate();
        }
    }

    public void remover(int idContratante, int idPrestador) throws SQLException {
        String sql = "DELETE FROM Servico WHERE idContratante=? AND idPrestador=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idContratante);
            ps.setInt(2, idPrestador);
            ps.executeUpdate();
        }
    }

    public List<Servico> listarTodos() throws SQLException {
        List<Servico> lista = new ArrayList<>();
        String sql = "SELECT * FROM Servico";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Servico s = new Servico();
                s.setIdContratante(rs.getInt("idContratante"));
                s.setIdPrestador(rs.getInt("idPrestador"));
                s.setLocal(rs.getInt("local"));
                s.setDescricao(rs.getString("descricao"));
                s.setNotaContratante(rs.getFloat("notaContratante"));
                s.setNotaPrestados(rs.getFloat("notaPrestados"));
                s.setAvaliacaoContratante(rs.getString("avaliacaoContratante"));
                s.setAvaliacaoPrestador(rs.getString("avaliacaoPrestador"));
                lista.add(s);
            }
        }
        return lista;
    }
}