package Dao;

import Conexao.Conexao;
import Model.Mensagem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MensagemDAO {

    public void inserir(Mensagem m) throws SQLException {
        String sql = "INSERT INTO Mensagem (idConversa, texto, horario, pessoa, oculta) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getIdConversa());
            ps.setString(2, m.getTexto());
            ps.setTimestamp(3, m.getHorario() != null ? Timestamp.valueOf(m.getHorario()) : null);
            ps.setBoolean(4, m.getPessoa());
            ps.setBoolean(5, m.getOculta());
            ps.executeUpdate();
        }
    }

    public void alterar(Mensagem m) throws SQLException {
        String sql = "UPDATE Mensagem SET idConversa=?, texto=?, horario=?, pessoa=?, oculta=? WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getIdConversa());
            ps.setString(2, m.getTexto());
            ps.setTimestamp(3, m.getHorario() != null ? Timestamp.valueOf(m.getHorario()) : null);
            ps.setBoolean(4, m.getPessoa());
            ps.setBoolean(5, m.getOculta());
            ps.setInt(6, m.getId());
            ps.executeUpdate();
        }
    }

    public void remover(int id) throws SQLException {
        String sql = "DELETE FROM Mensagem WHERE id=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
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
                m.setId(rs.getInt("id"));
                m.setIdConversa(rs.getInt("idConversa"));
                m.setTexto(rs.getString("texto"));

                Timestamp horarioSql = rs.getTimestamp("horario");
                if (horarioSql != null) {
                    m.setHorario(horarioSql.toLocalDateTime());
                }

                m.setPessoa(rs.getBoolean("pessoa"));
                m.setOculta(rs.getBoolean("oculta"));
                lista.add(m);
            }
        }
        return lista;
    }
}