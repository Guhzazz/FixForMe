package Dao;

import Conexao.Conexao;
import Model.Prestador;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PrestadorDAO {

    public void inserir(Prestador p) throws SQLException {
        String sql = "INSERT INTO Prestador (idContratante, cpf, local, ativo, notaPrestador, servicosPrestados, idPlano) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdContratante());
            ps.setString(2, p.getCpf());
            ps.setInt(3, p.getLocal());
            ps.setBoolean(4, p.getAtivo());
            ps.setFloat(5, p.getNotaPrestador());
            ps.setInt(6, p.getServicosPrestados());
            ps.setInt(7, p.getIdPlano());
            ps.executeUpdate();
        }
    }

    public void alterar(Prestador p) throws SQLException {
        String sql = "UPDATE Prestador SET cpf=?, local=?, ativo=?, notaPrestador=?, servicosPrestados=?, idPlano=? WHERE idContratante=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getCpf());
            ps.setInt(2, p.getLocal());
            ps.setBoolean(3, p.getAtivo());
            ps.setFloat(4, p.getNotaPrestador());
            ps.setInt(5, p.getServicosPrestados());
            ps.setInt(6, p.getIdPlano());
            ps.setInt(7, p.getIdContratante());
            ps.executeUpdate();
        }
    }

    public void remover(int idContratante) throws SQLException {
        String sql = "DELETE FROM Prestador WHERE idContratante=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idContratante);
            ps.executeUpdate();
        }
    }

    public List<Prestador> listarTodos() throws SQLException {
        List<Prestador> lista = new ArrayList<>();
        String sql = "SELECT * FROM Prestador";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Prestador p = new Prestador();
                p.setIdContratante(rs.getInt("idContratante"));
                p.setCpf(rs.getString("cpf"));
                p.setLocal(rs.getInt("local"));
                p.setAtivo(rs.getBoolean("ativo"));
                p.setNotaPrestador(rs.getFloat("notaPrestador"));
                p.setServicosPrestados(rs.getInt("servicosPrestados"));
                p.setIdPlano(rs.getInt("idPlano"));
                lista.add(p);
            }
        }
        return lista;
    }
}