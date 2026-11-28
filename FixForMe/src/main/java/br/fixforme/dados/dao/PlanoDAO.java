package br.fixforme.dados.dao;

import br.fixforme.dados.Conexao;
import br.fixforme.modelo.Plano;
import java.sql.*;

/** Tabela Plano. Os planos são fixos (enum Plano); o id é a posição no enum. */
public class PlanoDAO {

    public void inserir(Plano p) throws SQLException {
        String sql = "INSERT INTO Plano (id, nome, valor) VALUES (?, ?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.ordinal());
            ps.setString(2, p.rotulo());
            ps.setDouble(3, Double.parseDouble(p.preco().replaceAll("[^0-9,]", "").replace(',', '.')));   // "R$ 19,90" -> 19.9
            ps.executeUpdate();
        }
    }

    public int contar() throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Plano");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
