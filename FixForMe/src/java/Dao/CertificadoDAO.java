package Dao;

import Conexao.Conexao;
import Model.Certificado;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CertificadoDAO {

    public void inserir(Certificado c) throws SQLException {
        String sql = "INSERT INTO Certificado (idPrestador, descricao, imagem) VALUES (?, ?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, c.getIdPrestador());
            ps.setString(2, c.getDescricao());
            ps.setInt(3, c.getImagem());
            ps.executeUpdate();
        }
    }

    public void alterar(Certificado c) throws SQLException {
        String sql = "UPDATE Certificado SET idPrestador=?, descricao=?, imagem=? WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, c.getIdPrestador());
            ps.setString(2, c.getDescricao());
            ps.setInt(3, c.getImagem());
            ps.setInt(4, c.getId());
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

    public List<Certificado> listarTodos() throws SQLException {
        List<Certificado> lista = new ArrayList<>();
        String sql = "SELECT * FROM Certificado";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Certificado c = new Certificado();
                c.setId(rs.getInt("id"));
                c.setIdPrestador(rs.getInt("idPrestador"));
                c.setDescricao(rs.getString("descricao"));
                c.setImagem(rs.getInt("imagem"));
                lista.add(c);
            }
        }
        return lista;
    }
}