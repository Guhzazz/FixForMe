package Dao;

import Conexao.Conexao;
import Model.PrestadorTipos;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PrestadorTiposDAO {

    public void inserir(PrestadorTipos pt) throws SQLException {
        String sql = "INSERT INTO PrestadorTipos (idTipoServico, idPrestador) VALUES (?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pt.getIdTipoServico());
            ps.setInt(2, pt.getIdPrestador());
            ps.executeUpdate();
        }
    }

    public void remover(int idTipoServico, int idPrestador) throws SQLException {
        String sql = "DELETE FROM PrestadorTipos WHERE idTipoServico=? AND idPrestador=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTipoServico);
            ps.setInt(2, idPrestador);
            ps.executeUpdate();
        }
    }

    public List<PrestadorTipos> listarTodos() throws SQLException {
        List<PrestadorTipos> lista = new ArrayList<>();
        String sql = "SELECT * FROM PrestadorTipos";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PrestadorTipos pt = new PrestadorTipos();
                pt.setIdTipoServico(rs.getInt("idTipoServico"));
                pt.setIdPrestador(rs.getInt("idPrestador"));
                lista.add(pt);
            }
        }
        return lista;
    }
}