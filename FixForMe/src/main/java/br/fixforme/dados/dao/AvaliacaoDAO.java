package br.fixforme.dados.dao;

import br.fixforme.dados.Conexao;
import br.fixforme.modelo.Avaliacao;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Tabela Avaliacao: a nota que um lado deu ao outro depois de um serviço. */
public class AvaliacaoDAO {

    public void inserir(Avaliacao a) throws SQLException {
        String sql = "INSERT INTO Avaliacao (id, idServico, idAutor, idAlvo, alvoComoPrestador, nota, comentario, data) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, a.id);
            ps.setObject(2, a.servicoId == 0 ? null : a.servicoId);   // 0 = avaliação de exemplo, sem serviço
            ps.setLong(3, a.autorId);
            ps.setLong(4, a.alvoId);
            ps.setBoolean(5, a.alvoComoPrestador);
            ps.setInt(6, a.nota);
            ps.setString(7, a.comentario);
            ps.setTimestamp(8, ServicoDAO.data(a.data));
            ps.executeUpdate();
        }
    }

    public void remover(long id) throws SQLException {
        String sql = "DELETE FROM Avaliacao WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public List<Avaliacao> listarTodos() throws SQLException {
        List<Avaliacao> lista = new ArrayList<>();
        String sql = "SELECT * FROM Avaliacao";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Avaliacao a = new Avaliacao();
                a.id = rs.getLong("id");
                a.servicoId = rs.getLong("idServico");   // NULL vira 0
                a.autorId = rs.getLong("idAutor");
                a.alvoId = rs.getLong("idAlvo");
                a.alvoComoPrestador = rs.getBoolean("alvoComoPrestador");
                a.nota = rs.getInt("nota");
                a.comentario = rs.getString("comentario");
                a.data = ServicoDAO.data(rs.getTimestamp("data"));
                lista.add(a);
            }
        }
        return lista;
    }
}
