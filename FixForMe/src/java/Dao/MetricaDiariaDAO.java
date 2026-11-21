package Dao;

import Conexao.Conexao;
import Model.MetricaDiaria;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MetricaDiariaDAO {

    public void inserir(MetricaDiaria m) throws SQLException {
        String sql = "INSERT INTO MetricaDiaria (idPrestador, visualizacoes, acessos, dia) VALUES (?, ?, ?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getIdPrestador());
            ps.setInt(2, m.getVisualizacoes());
            ps.setInt(3, m.getAcessos());
            ps.setDate(4, m.getDia() != null ? Date.valueOf(m.getDia()) : null);
            ps.executeUpdate();
        }
    }

    public void alterar(MetricaDiaria m) throws SQLException {
        String sql = "UPDATE MetricaDiaria SET idPrestador=?, visualizacoes=?, acessos=?, dia=? WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getIdPrestador());
            ps.setInt(2, m.getVisualizacoes());
            ps.setInt(3, m.getAcessos());
            ps.setDate(4, m.getDia() != null ? Date.valueOf(m.getDia()) : null);
            ps.setInt(5, m.getId());
            ps.executeUpdate();
        }
    }

    public void remover(int id) throws SQLException {
        String sql = "DELETE FROM MetricaDiaria WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<MetricaDiaria> listarTodos() throws SQLException {
        List<MetricaDiaria> lista = new ArrayList<>();
        String sql = "SELECT * FROM MetricaDiaria";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                MetricaDiaria m = new MetricaDiaria();
                m.setId(rs.getInt("id"));
                m.setIdPrestador(rs.getInt("idPrestador"));
                m.setVisualizacoes(rs.getInt("visualizacoes"));
                m.setAcessos(rs.getInt("acessos"));

                Date diaSql = rs.getDate("dia");
                if (diaSql != null) {
                    m.setDia(diaSql.toLocalDate());
                }

                lista.add(m);
            }
        }
        return lista;
    }
}