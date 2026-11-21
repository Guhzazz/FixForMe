package Dao;

import Conexao.Conexao;
import Model.Contratante;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContratanteDAO {

    public void inserir(Contratante c) throws SQLException {
        String sql = "INSERT INTO Contratante (Nome, Senha, Email, Telefone, NotaContratante, DataCriacao, Descricao, ServicosContratados) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNome());
            ps.setString(2, c.getSenha());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getTelefone());
            ps.setFloat(5, c.getNotaContratante());
            ps.setDate(6, Date.valueOf(c.getDataCriacao()));
            ps.setString(7, c.getDescricao());
            ps.setInt(8, c.getServicosContratados());
            ps.executeUpdate();
        }
    }

    public void alterar(Contratante c) throws SQLException {
        String sql = "UPDATE Contratante SET Nome=?, Senha=?, Email=?, Telefone=?, NotaContratante=?, DataCriacao=?, Descricao=?, ServicosContratados=? WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNome());
            ps.setString(2, c.getSenha());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getTelefone());
            ps.setFloat(5, c.getNotaContratante());
            ps.setDate(6, Date.valueOf(c.getDataCriacao()));
            ps.setString(7, c.getDescricao());
            ps.setInt(8, c.getServicosContratados());
            ps.setInt(9, c.getId());
            ps.executeUpdate();
        }
    }

    public void remover(int id) throws SQLException {
        String sql = "DELETE FROM Contratante WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Contratante> listarTodos() throws SQLException {
        List<Contratante> lista = new ArrayList<>();
        String sql = "SELECT * FROM Contratante";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Contratante c = new Contratante();
                c.setId(rs.getInt("id"));
                c.setNome(rs.getString("Nome"));
                c.setSenha(rs.getString("Senha"));
                c.setEmail(rs.getString("Email"));
                c.setTelefone(rs.getString("Telefone"));
                c.setNotaContratante(rs.getFloat("NotaContratante"));
                
                Date dataSql = rs.getDate("DataCriacao");
                if (dataSql != null) {
                    c.setDataCriacao(dataSql.toLocalDate());
                }
                
                c.setDescricao(rs.getString("Descricao"));
                c.setServicosContratados(rs.getInt("ServicosContratados"));
                lista.add(c);
            }
        }
        return lista;
    }
}