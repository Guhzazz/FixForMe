package Dao;

import Conexao.Conexao;
import Model.Plano;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlanoDAO {

    public void inserir(Plano p) throws SQLException {
        String sql = "INSERT INTO Plano (nome, valor) VALUES (?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNome());
            ps.setFloat(2, p.getValor());
            ps.executeUpdate();
        }
    }

    public void alterar(Plano p) throws SQLException {
        String sql = "UPDATE Plano SET nome=?, valor=? WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNome());
            ps.setFloat(2, p.getValor());
            ps.setInt(3, p.getId());
            ps.executeUpdate();
        }
    }

    public void remover(int id) throws SQLException {
        String sql = "DELETE FROM Plano WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Plano> listarTodos() throws SQLException {
        List<Plano> lista = new ArrayList<>();
        String sql = "SELECT * FROM Plano";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Plano p = new Plano();
                p.setId(rs.getInt("id"));
                p.setNome(rs.getString("nome"));
                p.setValor(rs.getFloat("valor"));
                lista.add(p);
            }
        }
        return lista;
    }
}