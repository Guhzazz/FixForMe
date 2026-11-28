package br.fixforme.dados.dao;

import br.fixforme.dados.Conexao;
import br.fixforme.modelo.Notificacao;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Tabela Notificacao. */
public class NotificacaoDAO {

    public void inserir(Notificacao n) throws SQLException {
        String sql = "INSERT INTO Notificacao (idUsuario, area, icone, quem, texto, link, instante, lida, id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        executar(sql, n);
    }

    public void alterar(Notificacao n) throws SQLException {
        String sql = "UPDATE Notificacao SET idUsuario=?, area=?, icone=?, quem=?, texto=?, link=?, instante=?, lida=? WHERE id=?";
        executar(sql, n);
    }

    private void executar(String sql, Notificacao n) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, n.usuarioId);
            ps.setString(2, n.area);
            ps.setString(3, n.icone);
            ps.setString(4, n.quem);
            ps.setString(5, n.texto);
            ps.setString(6, n.link);
            ps.setTimestamp(7, ServicoDAO.data(n.instante));
            ps.setBoolean(8, n.lida);
            ps.setLong(9, n.id);
            ps.executeUpdate();
        }
    }

    public void remover(long id) throws SQLException {
        String sql = "DELETE FROM Notificacao WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public List<Notificacao> listarTodos() throws SQLException {
        List<Notificacao> lista = new ArrayList<>();
        String sql = "SELECT * FROM Notificacao";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Notificacao n = new Notificacao();
                n.id = rs.getLong("id");
                n.usuarioId = rs.getLong("idUsuario");
                n.area = rs.getString("area");
                n.icone = rs.getString("icone");
                n.quem = rs.getString("quem");
                n.texto = rs.getString("texto");
                n.link = rs.getString("link");
                n.instante = ServicoDAO.data(rs.getTimestamp("instante"));
                n.lida = rs.getBoolean("lida");
                lista.add(n);
            }
        }
        return lista;
    }
}
