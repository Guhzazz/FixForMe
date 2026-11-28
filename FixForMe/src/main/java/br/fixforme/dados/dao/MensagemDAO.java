package br.fixforme.dados.dao;

import br.fixforme.dados.Conexao;
import br.fixforme.modelo.Mensagem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Tabela Mensagem. idAutor NULL no banco = aviso do sistema (autorId 0 no Java). */
public class MensagemDAO {

    public void inserir(Mensagem m) throws SQLException {
        String sql = "INSERT INTO Mensagem (idConversa, idAutor, texto, horario, lida, id) VALUES (?, ?, ?, ?, ?, ?)";
        executar(sql, m);
    }

    public void alterar(Mensagem m) throws SQLException {
        String sql = "UPDATE Mensagem SET idConversa=?, idAutor=?, texto=?, horario=?, lida=? WHERE id=?";
        executar(sql, m);
    }

    private void executar(String sql, Mensagem m) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, m.conversaId);
            ps.setObject(2, m.autorId == 0 ? null : m.autorId);
            ps.setString(3, m.texto);
            ps.setTimestamp(4, ServicoDAO.data(m.instante));
            ps.setBoolean(5, m.lida);
            ps.setLong(6, m.id);
            ps.executeUpdate();
        }
    }

    public void remover(long id) throws SQLException {
        String sql = "DELETE FROM Mensagem WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public List<Mensagem> listarTodos() throws SQLException {
        List<Mensagem> lista = new ArrayList<>();
        String sql = "SELECT * FROM Mensagem";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Mensagem m = new Mensagem();
                m.id = rs.getLong("id");
                m.conversaId = rs.getLong("idConversa");
                m.autorId = rs.getLong("idAutor");   // NULL vira 0
                m.texto = rs.getString("texto");
                m.instante = ServicoDAO.data(rs.getTimestamp("horario"));
                m.lida = rs.getBoolean("lida");
                lista.add(m);
            }
        }
        return lista;
    }
}
