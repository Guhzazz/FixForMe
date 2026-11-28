package br.fixforme.dados.dao;

import br.fixforme.dados.Conexao;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/** Tabela TipoServico (as categorias: Pintor, Encanador...). */
public class TipoServicoDAO {

    public void inserir(int id, String nome) throws SQLException {
        String sql = "INSERT INTO TipoServico (id, nome) VALUES (?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, nome);
            ps.executeUpdate();
        }
    }

    /** Nome da categoria -> id. */
    public Map<String, Integer> listarTodos() throws SQLException {
        Map<String, Integer> tipos = new HashMap<>();
        String sql = "SELECT * FROM TipoServico";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tipos.put(rs.getString("nome"), rs.getInt("id"));
            }
        }
        return tipos;
    }
}
