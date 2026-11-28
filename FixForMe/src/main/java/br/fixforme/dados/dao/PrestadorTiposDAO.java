package br.fixforme.dados.dao;

import br.fixforme.dados.Conexao;
import br.fixforme.modelo.Usuario;
import java.sql.*;
import java.util.List;

/** Tabela PrestadorTipos: quais categorias cada prestador atende. */
public class PrestadorTiposDAO {

    public void inserir(int idTipoServico, long idPrestador) throws SQLException {
        String sql = "INSERT INTO PrestadorTipos (idTipoServico, idPrestador) VALUES (?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTipoServico);
            ps.setLong(2, idPrestador);
            ps.executeUpdate();
        }
    }

    /** Apaga todas as categorias de um prestador (usado antes de gravar a lista nova). */
    public void removerDoPrestador(long idPrestador) throws SQLException {
        String sql = "DELETE FROM PrestadorTipos WHERE idPrestador=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idPrestador);
            ps.executeUpdate();
        }
    }

    /** Preenche u.categorias com os nomes (junta com TipoServico). */
    public void carregarEm(List<Usuario> usuarios) throws SQLException {
        String sql = "SELECT pt.idPrestador, t.nome FROM PrestadorTipos pt JOIN TipoServico t ON t.id = pt.idTipoServico";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                long id = rs.getLong("idPrestador");
                usuarios.stream().filter(u -> u.id == id).findFirst().orElseThrow().categorias.add(rs.getString("nome"));
            }
        }
    }
}
