package Dao;

import Conexao.Conexao;
import Model.TipoServico;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TipoServicoDAO {

    public void inserir(TipoServico ts) throws SQLException {
        String sql = "INSERT INTO TipoServico (nome) VALUES (?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ts.getNome());
            ps.executeUpdate();
        }
    }

    public void alterar(TipoServico ts) throws SQLException {
        String sql = "UPDATE TipoServico SET nome=? WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ts.getNome());
            ps.setInt(2, ts.getId());
            ps.executeUpdate();
        }
    }

    public void remover(int id) throws SQLException {
        String sql = "DELETE FROM TipoServico WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<TipoServico> listarTodos() throws SQLException {
        List<TipoServico> lista = new ArrayList<>();
        String sql = "SELECT * FROM TipoServico";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TipoServico ts = new TipoServico();
                ts.setId(rs.getInt("id"));
                ts.setNome(rs.getString("nome"));
                lista.add(ts);
            }
        }
        return lista;
    }
}