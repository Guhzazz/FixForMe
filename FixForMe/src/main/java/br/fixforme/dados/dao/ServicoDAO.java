package br.fixforme.dados.dao;

import br.fixforme.dados.Conexao;
import br.fixforme.modelo.Servico;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Tabela Servico: os pedidos e o estado de cada um. */
public class ServicoDAO {

    public void inserir(Servico s) throws SQLException {
        String sql = "INSERT INTO Servico (idContratante, idPrestador, cidade, endereco, descricao, estado, criadoEm, aceitoEm, "
                + "concluidoContratante, concluidoPrestador, avaliadoContratante, avaliadoPrestador, motivoCancelamento, canceladoPor, id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        executar(sql, s);
    }

    public void alterar(Servico s) throws SQLException {
        String sql = "UPDATE Servico SET idContratante=?, idPrestador=?, cidade=?, endereco=?, descricao=?, estado=?, criadoEm=?, aceitoEm=?, "
                + "concluidoContratante=?, concluidoPrestador=?, avaliadoContratante=?, avaliadoPrestador=?, motivoCancelamento=?, canceladoPor=? "
                + "WHERE id=?";
        executar(sql, s);
    }

    private void executar(String sql, Servico s) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, s.contratanteId);
            ps.setLong(2, s.prestadorId);
            ps.setString(3, s.cidade);
            ps.setString(4, s.endereco);
            ps.setString(5, s.descricao);
            ps.setString(6, s.estado.name());
            ps.setTimestamp(7, data(s.criadoEm));
            ps.setTimestamp(8, data(s.aceitoEm));
            ps.setBoolean(9, s.concluidoPeloContratante);
            ps.setBoolean(10, s.concluidoPeloPrestador);
            ps.setBoolean(11, s.avaliadoPeloContratante);
            ps.setBoolean(12, s.avaliadoPeloPrestador);
            ps.setString(13, s.motivoCancelamento);
            ps.setObject(14, s.canceladoPor == 0 ? null : s.canceladoPor);   // 0 = ninguém cancelou
            ps.setLong(15, s.id);
            ps.executeUpdate();
        }
    }

    public void remover(long id) throws SQLException {
        String sql = "DELETE FROM Servico WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public List<Servico> listarTodos() throws SQLException {
        List<Servico> lista = new ArrayList<>();
        String sql = "SELECT * FROM Servico";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Servico s = new Servico();
                s.id = rs.getLong("id");
                s.contratanteId = rs.getLong("idContratante");
                s.prestadorId = rs.getLong("idPrestador");
                s.cidade = rs.getString("cidade");
                s.endereco = rs.getString("endereco");
                s.descricao = rs.getString("descricao");
                s.estado = Servico.Estado.valueOf(rs.getString("estado"));
                s.criadoEm = data(rs.getTimestamp("criadoEm"));
                s.aceitoEm = data(rs.getTimestamp("aceitoEm"));
                s.concluidoPeloContratante = rs.getBoolean("concluidoContratante");
                s.concluidoPeloPrestador = rs.getBoolean("concluidoPrestador");
                s.avaliadoPeloContratante = rs.getBoolean("avaliadoContratante");
                s.avaliadoPeloPrestador = rs.getBoolean("avaliadoPrestador");
                s.motivoCancelamento = rs.getString("motivoCancelamento");
                s.canceladoPor = rs.getLong("canceladoPor");   // NULL vira 0
                lista.add(s);
            }
        }
        return lista;
    }

    static Timestamp data(LocalDateTime t) { return t == null ? null : Timestamp.valueOf(t); }

    static LocalDateTime data(Timestamp t) { return t == null ? null : t.toLocalDateTime(); }
}
